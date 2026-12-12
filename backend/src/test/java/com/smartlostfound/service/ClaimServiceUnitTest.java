package com.smartlostfound.service;

import com.smartlostfound.dto.request.ClaimRequest;
import com.smartlostfound.dto.request.ClaimReviewRequest;
import com.smartlostfound.dto.response.ClaimDto;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ConflictException;
import com.smartlostfound.exception.ForbiddenException;
import com.smartlostfound.repository.ClaimRepository;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.repository.RecoveryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClaimServiceUnitTest {

    @Mock
    private ClaimRepository claimRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private RecoveryRepository recoveryRepository;
    @Mock
    private FileStorageService fileStorageService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ClaimService claimService;

    private User reporter;
    private User claimant;
    private User admin;
    private Item foundItem;

    @BeforeEach
    void setUp() {
        reporter = new User();
        reporter.setId(1L);
        reporter.setFullName("Reporter");
        reporter.setEmail("reporter@campus.edu");
        reporter.setRole(Role.USER);

        claimant = new User();
        claimant.setId(2L);
        claimant.setFullName("Claimant");
        claimant.setEmail("claimant@campus.edu");
        claimant.setRole(Role.USER);

        admin = new User();
        admin.setId(3L);
        admin.setFullName("Admin");
        admin.setEmail("admin@campus.edu");
        admin.setRole(Role.ADMIN);

        foundItem = new Item();
        foundItem.setId(10L);
        foundItem.setReferenceId("FND-2026-1001");
        foundItem.setItemName("AirPods Pro");
        foundItem.setItemType(ItemType.FOUND);
        foundItem.setStatus(ItemStatus.FOUND);
        foundItem.setReportedBy(reporter);
    }

    @Test
    void submitClaim_setsPendingStatusAndNeverAutoApproves() {
        ClaimRequest request = new ClaimRequest();
        request.setItemReferenceId("FND-2026-1001");
        request.setOwnershipReason("Dropped near library entrance yesterday evening.");
        request.setIdentifyingDetails("Engraved initials A.S. inside charging case.");
        request.setContactDetails("555-1234");

        when(itemRepository.findByReferenceId("FND-2026-1001")).thenReturn(Optional.of(foundItem));
        when(claimRepository.existsByItemIdAndClaimantIdAndStatusIn(any(), any(), any())).thenReturn(false);
        when(claimRepository.existsByClaimReferenceId(any())).thenReturn(false);
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> {
            Claim c = inv.getArgument(0);
            c.setId(55L);
            return c;
        });

        ClaimDto result = claimService.submitClaim(request, null, claimant);

        assertThat(result.getStatus()).isEqualTo(ClaimStatus.PENDING);
        assertThat(foundItem.getStatus()).isEqualTo(ItemStatus.CLAIM_PENDING);
        verify(notificationService, times(2)).notifyUser(any(), any(), any(), any(), any());
    }

    @Test
    void submitClaim_preventsDuplicatePendingClaim() {
        ClaimRequest request = new ClaimRequest();
        request.setItemReferenceId("FND-2026-1001");
        request.setOwnershipReason("It is mine.");
        request.setIdentifyingDetails("Case sticker");
        request.setContactDetails("555-1234");

        when(itemRepository.findByReferenceId("FND-2026-1001")).thenReturn(Optional.of(foundItem));
        when(claimRepository.existsByItemIdAndClaimantIdAndStatusIn(any(), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> claimService.submitClaim(request, null, claimant))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void approveClaim_blocksSelfApprovalByAdmin() {
        Claim selfClaim = new Claim();
        selfClaim.setId(77L);
        selfClaim.setClaimReferenceId("CLM-2026-9999");
        selfClaim.setItem(foundItem);
        selfClaim.setClaimant(admin);
        selfClaim.setStatus(ClaimStatus.PENDING);

        when(claimRepository.findById(77L)).thenReturn(Optional.of(selfClaim));

        assertThatThrownBy(() -> claimService.approveClaim(77L, new ClaimReviewRequest(), admin))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("own ownership claims");
    }

    @Test
    void approveClaim_createsRecoveryAndRejectsCompetingClaims() {
        Claim primary = new Claim();
        primary.setId(100L);
        primary.setClaimReferenceId("CLM-2026-0001");
        primary.setItem(foundItem);
        primary.setClaimant(claimant);
        primary.setStatus(ClaimStatus.PENDING);

        User otherUser = new User();
        otherUser.setId(9L);
        otherUser.setEmail("other@campus.edu");

        Claim competing = new Claim();
        competing.setId(101L);
        competing.setClaimReferenceId("CLM-2026-0002");
        competing.setItem(foundItem);
        competing.setClaimant(otherUser);
        competing.setStatus(ClaimStatus.PENDING);

        when(claimRepository.findById(100L)).thenReturn(Optional.of(primary));
        when(claimRepository.save(any(Claim.class))).thenAnswer(inv -> inv.getArgument(0));
        when(claimRepository.findByItemIdAndStatusIn(eq(10L), any())).thenReturn(List.of(primary, competing));
        when(recoveryRepository.findByItemId(10L)).thenReturn(Optional.empty());

        ClaimReviewRequest review = new ClaimReviewRequest();
        review.setRemarks("Verified engraving");

        ClaimDto approved = claimService.approveClaim(100L, review, admin);

        assertThat(approved.getStatus()).isEqualTo(ClaimStatus.APPROVED);
        assertThat(foundItem.getStatus()).isEqualTo(ItemStatus.CLAIM_APPROVED);
        assertThat(competing.getStatus()).isEqualTo(ClaimStatus.REJECTED);
        verify(recoveryRepository, times(1)).save(any(Recovery.class));
    }

    @Test
    void submitClaim_rejectsLostItemClaims() {
        foundItem.setItemType(ItemType.LOST);
        foundItem.setStatus(ItemStatus.LOST);
        ClaimRequest request = new ClaimRequest();
        request.setItemReferenceId("FND-2026-1001");
        request.setOwnershipReason("Lost item claim attempt");
        request.setIdentifyingDetails("Details");
        request.setContactDetails("555-1234");

        when(itemRepository.findByReferenceId("FND-2026-1001")).thenReturn(Optional.of(foundItem));

        assertThatThrownBy(() -> claimService.submitClaim(request, null, claimant))
                .isInstanceOf(BadRequestException.class);
    }
}
