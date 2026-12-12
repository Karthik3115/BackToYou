package com.smartlostfound;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlostfound.dto.request.*;
import com.smartlostfound.entity.Role;
import com.smartlostfound.entity.User;
import com.smartlostfound.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SmartLostFoundIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String studentToken;
    private String finderToken;

    @BeforeEach
    void setupUsersAndTokens() throws Exception {
        if (userRepository.findByEmailIgnoreCase("admin-test@campus.edu").isEmpty()) {
            User admin = new User();
            admin.setFullName("Test Admin");
            admin.setEmail("admin-test@campus.edu");
            admin.setPassword(passwordEncoder.encode("Password@123"));
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }
        if (userRepository.findByEmailIgnoreCase("finder-test@campus.edu").isEmpty()) {
            User finder = new User();
            finder.setFullName("Test Finder");
            finder.setEmail("finder-test@campus.edu");
            finder.setPassword(passwordEncoder.encode("Password@123"));
            finder.setRole(Role.USER);
            finder.setActive(true);
            userRepository.save(finder);
        }
        if (userRepository.findByEmailIgnoreCase("student-test@campus.edu").isEmpty()) {
            RegisterRequest reg = new RegisterRequest();
            reg.setFullName("Test Student");
            reg.setEmail("student-test@campus.edu");
            reg.setPassword("Password@123");
            reg.setPhone("555-0199");
            reg.setDepartment("Computer Science");

            mockMvc.perform(post("/api/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(reg)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.token").isNotEmpty());
        }

        adminToken = loginAndGetToken("admin-test@campus.edu", "Password@123");
        studentToken = loginAndGetToken("student-test@campus.edu", "Password@123");
        finderToken = loginAndGetToken("finder-test@campus.edu", "Password@123");
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("token").asText();
    }

    @Test
    void jwtAuthorization_blocksProtectedEndpointsWithoutTokenAndBlocksAdminRoutesForUsers() throws Exception {
        // Unauthenticated access to protected route -> 401
        mockMvc.perform(get("/api/claims/my-claims"))
                .andExpect(status().isUnauthorized());

        // Student accessing admin endpoints -> 403
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Admin accessing admin endpoints -> 200
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void fullWorkflow_lostFoundSearchClaimApproveRejectAndRecoveryConfirmation() throws Exception {
        // 1. Report Lost Item
        ItemRequest lostReq = new ItemRequest();
        lostReq.setItemName("Dell XPS 13 Charger");
        lostReq.setCategory("Electronics");
        lostReq.setDescription("65W USB-C black laptop charger left in lecture hall.");
        lostReq.setColor("Black");
        lostReq.setBrand("Dell");
        lostReq.setLocation("Hall A");
        lostReq.setEventDate(LocalDate.now().minusDays(1));
        lostReq.setSensitiveDetails("Green tape wrapped near plug");

        mockMvc.perform(post("/api/items/lost")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(lostReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("LOST"))
                .andExpect(jsonPath("$.data.referenceId").isNotEmpty());

        // 2. Report Found Item by another user with hidden sensitive details
        ItemRequest foundReq = new ItemRequest();
        foundReq.setItemName("Silver Casio Scientific Calculator");
        foundReq.setCategory("Electronics");
        foundReq.setDescription("Found on the back desk after calculus midterm.");
        foundReq.setColor("Silver");
        foundReq.setBrand("Casio");
        foundReq.setLocation("Science Building 301");
        foundReq.setEventDate(LocalDate.now().minusDays(1));
        foundReq.setSensitiveDetails("Name 'K. Verma' scratched on battery cover");
        foundReq.setStorageLocation("Science Dean Reception");

        MvcResult foundRes = mockMvc.perform(post("/api/items/found")
                        .header("Authorization", "Bearer " + finderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foundReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("FOUND"))
                .andReturn();

        JsonNode foundNode = objectMapper.readTree(foundRes.getResponse().getContentAsString()).path("data");
        long foundItemId = foundNode.path("id").asLong();
        String foundRefId = foundNode.path("referenceId").asText();

        // 3. Public detail hides sensitiveDetails, while owner sees it
        mockMvc.perform(get("/api/items/" + foundItemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sensitiveDetails").doesNotExist());

        // 4. Unauthorized user cannot edit someone else's item
        mockMvc.perform(put("/api/items/" + foundItemId)
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foundReq)))
                .andExpect(status().isForbidden());

        // 5. Search item by keyword and category
        mockMvc.perform(get("/api/items/search")
                        .param("keyword", "Casio")
                        .param("category", "Electronics")
                        .param("itemType", "FOUND"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].referenceId").value(foundRefId));

        // 6. Image upload validation
        MockMultipartFile validPng = new MockMultipartFile("file", "item.png", "image/png", new byte[]{10, 20, 30});
        mockMvc.perform(multipart("/api/files/upload")
                        .file(validPng)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.filename").isNotEmpty());

        MockMultipartFile invalidFile = new MockMultipartFile("file", "script.sh", "text/plain", "echo hi".getBytes());
        mockMvc.perform(multipart("/api/files/upload")
                        .file(invalidFile)
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isBadRequest());

        // 7. Submit Claim
        ClaimRequest claimReq = new ClaimRequest();
        claimReq.setItemReferenceId(foundRefId);
        claimReq.setOwnershipReason("Left my calculator after calculus exam in room 301.");
        claimReq.setApproximatePurchaseDate(LocalDate.now().minusMonths(4));
        claimReq.setIdentifyingDetails("Scratched initials on back battery cover.");
        claimReq.setContactDetails("555-0199");

        MvcResult claimRes = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        long claimId = objectMapper.readTree(claimRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 8. Admin approves claim
        ClaimReviewRequest approveReq = new ClaimReviewRequest();
        approveReq.setRemarks("Verified initials on battery cover.");
        mockMvc.perform(put("/api/admin/claims/" + claimId + "/approve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approveReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // 9. Admin verifies handover -> item becomes RECOVERED
        RecoveryConfirmRequest handoverReq = new RecoveryConfirmRequest();
        handoverReq.setConfirmationDetails("Handed over after ID check.");
        mockMvc.perform(post("/api/admin/recoveries/" + foundItemId + "/handover")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(handoverReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recoveryStatus").value("HANDED_OVER"))
                .andExpect(jsonPath("$.data.itemStatus").value("RECOVERED"));

        // 10. Owner confirms collection
        RecoveryConfirmRequest ownerConfirm = new RecoveryConfirmRequest();
        ownerConfirm.setConfirmationDetails("Collected in good condition.");
        mockMvc.perform(post("/api/recovery/" + foundItemId + "/confirm")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ownerConfirm)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recoveryStatus").value("CONFIRMED_BY_OWNER"))
                .andExpect(jsonPath("$.data.ownerConfirmed").value(true));

        // 11. Notifications were created for claimant
        MvcResult notifRes = mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode notifRoot = objectMapper.readTree(notifRes.getResponse().getContentAsString());
        assertThat(notifRoot.path("data").path("unreadCount").asLong()).isGreaterThan(0L);
    }

    @Test
    void claimRejection_updatesClaimAndItemStatus() throws Exception {
        ItemRequest foundReq = new ItemRequest();
        foundReq.setItemName("Blue Umbrella");
        foundReq.setCategory("Accessories");
        foundReq.setDescription("Compact umbrella left at bus bay.");
        foundReq.setLocation("Bus Bay 2");
        foundReq.setEventDate(LocalDate.now());

        MvcResult foundRes = mockMvc.perform(post("/api/items/found")
                        .header("Authorization", "Bearer " + finderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foundReq)))
                .andExpect(status().isCreated())
                .andReturn();
        String foundRefId = objectMapper.readTree(foundRes.getResponse().getContentAsString())
                .path("data").path("referenceId").asText();

        ClaimRequest claimReq = new ClaimRequest();
        claimReq.setItemReferenceId(foundRefId);
        claimReq.setOwnershipReason("Maybe mine");
        claimReq.setIdentifyingDetails("Blue fabric");
        claimReq.setContactDetails("555-0199");

        MvcResult claimRes = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimReq)))
                .andExpect(status().isCreated())
                .andReturn();
        long claimId = objectMapper.readTree(claimRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        ClaimReviewRequest rejectReq = new ClaimReviewRequest();
        rejectReq.setRemarks("Unable to verify unique serial/handle mark.");
        mockMvc.perform(put("/api/admin/claims/" + claimId + "/reject")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rejectReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.itemStatus").value("CLAIM_REJECTED"));
    }
}
