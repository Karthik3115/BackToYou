package com.smartlostfound;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartlostfound.dto.request.ClaimRequest;
import com.smartlostfound.dto.request.ClaimReviewRequest;
import com.smartlostfound.dto.request.ItemRequest;
import com.smartlostfound.dto.request.LoginRequest;
import com.smartlostfound.dto.request.RegisterRequest;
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

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LostFoundIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String moderatorToken;
    private String reporterToken;
    private String claimantToken;

    @BeforeEach
    void setUpUsersAndTokens() throws Exception {
        if (userRepository.findByEmailIgnoreCase("admin.int@test.edu").isEmpty()) {
            createUser("Admin Int", "admin.int@test.edu", "Password@123", Role.ADMIN);
        }
        if (userRepository.findByEmailIgnoreCase("mod.int@test.edu").isEmpty()) {
            createUser("Mod Int", "mod.int@test.edu", "Password@123", Role.MODERATOR);
        }
        if (userRepository.findByEmailIgnoreCase("reporter.int@test.edu").isEmpty()) {
            createUser("Reporter Int", "reporter.int@test.edu", "Password@123", Role.USER);
        }
        if (userRepository.findByEmailIgnoreCase("claimant.int@test.edu").isEmpty()) {
            createUser("Claimant Int", "claimant.int@test.edu", "Password@123", Role.USER);
        }

        adminToken = loginAndGetToken("admin.int@test.edu", "Password@123");
        moderatorToken = loginAndGetToken("mod.int@test.edu", "Password@123");
        reporterToken = loginAndGetToken("reporter.int@test.edu", "Password@123");
        claimantToken = loginAndGetToken("claimant.int@test.edu", "Password@123");
    }

    @Test
    void registerAndLogin_shouldReturnValidJwtAndProtectAdminRoutes() throws Exception {
        RegisterRequest reg = new RegisterRequest();
        reg.setFullName("Fresh Student");
        reg.setEmail("fresh.student+" + System.nanoTime() + "@test.edu");
        reg.setPassword("Password@123");
        reg.setPhone("555-0199");
        reg.setDepartment("Physics");

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.user.role").value("USER"))
                .andReturn();

        String studentToken = objectMapper.readTree(regResult.getResponse().getContentAsString())
                .path("data").path("token").asText();

        // Unauthenticated admin access -> 401
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());

        // Student accessing admin API -> 403
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // Moderator accessing admin API -> 403
        mockMvc.perform(get("/api/admin/users")
                        .header("Authorization", "Bearer " + moderatorToken))
                .andExpect(status().isForbidden());

        // Admin accessing admin API -> 200
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    void fullEndToEndWorkflow_lostFoundSearchClaimApproveRecover() throws Exception {
        // 1. Report Lost Item with image upload
        ItemRequest lostReq = new ItemRequest();
        lostReq.setItemName("ThinkPad X1 Carbon");
        lostReq.setCategory("Electronics");
        lostReq.setDescription("Black matte business laptop with red trackpoint lost near lecture hall.");
        lostReq.setColor("Black");
        lostReq.setBrand("Lenovo");
        lostReq.setLocation("Lecture Hall 3");
        lostReq.setEventDate(LocalDate.now().minusDays(1));
        lostReq.setSensitiveDetails("Asset tag LNV-9921 on bottom cover");
        lostReq.setContactInfo("claimant.int@test.edu");

        MockMultipartFile itemPart = new MockMultipartFile(
                "item", "", "application/json", objectMapper.writeValueAsBytes(lostReq));
        MockMultipartFile imgPart = new MockMultipartFile(
                "image", "thinkpad.png", "image/png", new byte[]{1, 2, 3, 4});

        mockMvc.perform(multipart("/api/items/lost")
                        .file(itemPart)
                        .file(imgPart)
                        .header("Authorization", "Bearer " + claimantToken))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.referenceId", startsWith("LST-")))
                .andExpect(jsonPath("$.data.status").value("LOST"))
                .andExpect(jsonPath("$.data.imagePath", endsWith(".png")));

        // 2. Register Found Item with sensitive details
        ItemRequest foundReq = new ItemRequest();
        foundReq.setItemName("Silver Apple Watch Series 9");
        foundReq.setCategory("Electronics");
        foundReq.setDescription("45mm aluminum smartwatch with midnight sport band found on gym bench.");
        foundReq.setColor("Silver");
        foundReq.setBrand("Apple");
        foundReq.setLocation("Campus Gym");
        foundReq.setEventDate(LocalDate.now().minusDays(1));
        foundReq.setSensitiveDetails("Engraved initials M.K. on back case");
        foundReq.setStorageLocation("Main Security Desk Drawer 2");

        MvcResult foundRes = mockMvc.perform(post("/api/items/found")
                        .header("Authorization", "Bearer " + reporterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foundReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.referenceId", startsWith("FND-")))
                .andExpect(jsonPath("$.data.status").value("FOUND"))
                .andReturn();

        JsonNode foundNode = objectMapper.readTree(foundRes.getResponse().getContentAsString()).path("data");
        long foundItemId = foundNode.path("id").asLong();
        String foundRefId = foundNode.path("referenceId").asText();

        // 3. Public Search hides sensitiveDetails
        mockMvc.perform(get("/api/items/search")
                        .param("query", "Apple Watch")
                        .param("itemType", "FOUND")
                        .param("location", "Gym"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].referenceId").value(foundRefId))
                .andExpect(jsonPath("$.data.content[0].sensitiveDetails").doesNotExist());

        // 4. Claimant submits ownership claim
        ClaimRequest claimReq = new ClaimRequest();
        claimReq.setItemReferenceId(foundRefId);
        claimReq.setOwnershipReason("Left my smartwatch on the locker bench after workout.");
        claimReq.setApproximatePurchaseDate(LocalDate.now().minusMonths(4));
        claimReq.setIdentifyingDetails("Back case has engraved initials M.K. and small scratch on crown.");
        claimReq.setContactDetails("claimant.int@test.edu");

        MvcResult claimRes = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + claimantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.claimReferenceId", startsWith("CLM-")))
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        long claimId = objectMapper.readTree(claimRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        // 5. Moderator forwards claim to admin
        mockMvc.perform(put("/api/moderator/claims/" + claimId + "/forward")
                        .header("Authorization", "Bearer " + moderatorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notes\":\"Matches engraved initials\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FORWARDED"));

        // 6. Admin approves claim
        ClaimReviewRequest approveReq = new ClaimReviewRequest();
        approveReq.setRemarks("Verified initials M.K. against stored item");

        mockMvc.perform(put("/api/admin/claims/" + claimId + "/approve")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(approveReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // 7. Admin verifies handover -> status RECOVERED
        mockMvc.perform(post("/api/recovery/" + foundItemId + "/confirm")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"confirmationDetails\":\"ID checked and handed over at desk\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recoveryStatus").value("HANDED_OVER"))
                .andExpect(jsonPath("$.data.itemStatus").value("RECOVERED"));

        // 8. Owner confirms collection -> CONFIRMED_BY_OWNER
        mockMvc.perform(post("/api/recovery/" + foundItemId + "/confirm")
                        .header("Authorization", "Bearer " + claimantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"confirmationDetails\":\"Received smartwatch in good condition\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.recoveryStatus").value("CONFIRMED_BY_OWNER"))
                .andExpect(jsonPath("$.data.ownerConfirmed").value(true));

        // 9. Notifications & Analytics endpoints return real DB-derived data
        mockMvc.perform(get("/api/notifications")
                        .header("Authorization", "Bearer " + claimantToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount", greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/api/admin/analytics")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalItems", greaterThanOrEqualTo(2)))
                .andExpect(jsonPath("$.data.totalRecoveries", greaterThanOrEqualTo(1)));
    }

    @Test
    void rejectClaim_shouldUpdateClaimAndItemStatus() throws Exception {
        ItemRequest foundReq = new ItemRequest();
        foundReq.setItemName("Red Umbrella");
        foundReq.setCategory("Accessories");
        foundReq.setDescription("Compact folding red umbrella found near library stairs.");
        foundReq.setColor("Red");
        foundReq.setBrand("Totes");
        foundReq.setLocation("Main Library");
        foundReq.setEventDate(LocalDate.now());
        foundReq.setSensitiveDetails("Handle has custom monogram J.D.");

        MvcResult foundRes = mockMvc.perform(post("/api/items/found")
                        .header("Authorization", "Bearer " + reporterToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(foundReq)))
                .andExpect(status().isCreated())
                .andReturn();

        String foundRef = objectMapper.readTree(foundRes.getResponse().getContentAsString())
                .path("data").path("referenceId").asText();

        ClaimRequest claimReq = new ClaimRequest();
        claimReq.setItemReferenceId(foundRef);
        claimReq.setOwnershipReason("Think this might be my umbrella");
        claimReq.setIdentifyingDetails("Plain red handle");
        claimReq.setContactDetails("claimant.int@test.edu");

        MvcResult claimRes = mockMvc.perform(post("/api/claims")
                        .header("Authorization", "Bearer " + claimantToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(claimReq)))
                .andExpect(status().isCreated())
                .andReturn();

        long claimId = objectMapper.readTree(claimRes.getResponse().getContentAsString())
                .path("data").path("id").asLong();

        ClaimReviewRequest rejectReq = new ClaimReviewRequest();
        rejectReq.setRemarks("Identifying details do not match monogram");

        mockMvc.perform(put("/api/admin/claims/" + claimId + "/reject")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rejectReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.itemStatus").value("CLAIM_REJECTED"));
    }

    private void createUser(String name, String email, String rawPassword, Role role) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setActive(true);
        userRepository.save(user);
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
        String token = objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("token").asText();
        assertFalse(token.isBlank());
        return token;
    }
}
