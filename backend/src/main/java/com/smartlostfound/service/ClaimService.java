package com.smartlostfound.service;

import com.smartlostfound.dto.request.ClaimRequest;
import com.smartlostfound.dto.request.ClaimReviewRequest;
import com.smartlostfound.dto.response.ClaimDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ConflictException;
import com.smartlostfound.exception.ForbiddenException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.ClaimRepository;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.repository.RecoveryRepository;
import com.smartlostfound.util.ReferenceIdGenerator;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ItemRepository itemRepository;
    private final RecoveryRepository recoveryRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public ClaimService(ClaimRepository claimRepository,
                        ItemRepository itemRepository,
                        RecoveryRepository recoveryRepository,
                        FileStorageService fileStorageService,
                        NotificationService notificationService,
                        AuditLogService auditLogService) {
        this.claimRepository = claimRepository;
        this.itemRepository = itemRepository;
        this.recoveryRepository = recoveryRepository;
        this.fileStorageService = fileStorageService;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public ClaimDto submitClaim(ClaimRequest request, MultipartFile document, User claimant) {
        Item item = itemRepository.findByReferenceId(request.getItemReferenceId().trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Item not found with reference ID: " + request.getItemReferenceId()));

        if (item.getItemType() != ItemType.FOUND) {
            throw new BadRequestException("Ownership claims can only be submitted for FOUND items");
        }
        if (item.getStatus() == ItemStatus.CLAIM_APPROVED
                || item.getStatus() == ItemStatus.RECOVERED
                || item.getStatus() == ItemStatus.CLOSED) {
            throw new BadRequestException("This item is no longer available for claims (status: " + item.getStatus() + ")");
        }
        if (item.getReportedBy() != null && item.getReportedBy().getId().equals(claimant.getId())) {
            throw new BadRequestException("You cannot submit an ownership claim on an item you reported");
        }

        boolean alreadyClaimed = claimRepository.existsByItemIdAndClaimantIdAndStatusIn(
                item.getId(), claimant.getId(), List.of(ClaimStatus.PENDING, ClaimStatus.FORWARDED));
        if (alreadyClaimed) {
            throw new ConflictException("You already have an active pending claim for this item");
        }

        Claim claim = new Claim();
        claim.setClaimReferenceId(generateUniqueClaimReferenceId());
        claim.setItem(item);
        claim.setClaimant(claimant);
        claim.setOwnershipReason(request.getOwnershipReason().trim());
        claim.setApproximatePurchaseDate(request.getApproximatePurchaseDate());
        claim.setIdentifyingDetails(request.getIdentifyingDetails().trim());
        claim.setContactDetails(request.getContactDetails().trim());
        claim.setStatus(ClaimStatus.PENDING);

        if (document != null && !document.isEmpty()) {
            claim.setSupportingDocumentPath(fileStorageService.storeImage(document));
        } else if (StringUtils.hasText(request.getSupportingDocumentPath())) {
            claim.setSupportingDocumentPath(request.getSupportingDocumentPath().trim());
        }

        Claim savedClaim = claimRepository.save(claim);

        item.setStatus(ItemStatus.CLAIM_PENDING);
        itemRepository.save(item);

        auditLogService.log(claimant, "CLAIM_SUBMITTED", "Claim", savedClaim.getId(),
                "Submitted claim " + savedClaim.getClaimReferenceId() + " for item " + item.getReferenceId());

        notificationService.notifyUser(
                claimant,
                "Ownership Claim Submitted",
                "Your claim " + savedClaim.getClaimReferenceId() + " for \"" + item.getItemName()
                        + "\" (" + item.getReferenceId() + ") is pending administrator verification.",
                "CLAIM_SUBMITTED",
                savedClaim.getClaimReferenceId()
        );

        if (item.getReportedBy() != null) {
            notificationService.notifyUser(
                    item.getReportedBy(),
                    "Claim Received for Found Item",
                    "An ownership claim (" + savedClaim.getClaimReferenceId() + ") was submitted for \""
                            + item.getItemName() + "\" (" + item.getReferenceId() + ").",
                    "STATUS_CHANGED",
                    item.getReferenceId()
            );
        }

        return ClaimDto.from(savedClaim, false);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClaimDto> getMyClaims(Long claimantId, int page, int size) {
        Page<ClaimDto> claims = claimRepository
                .findByClaimantIdOrderByCreatedAtDesc(claimantId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)))
                .map(claim -> ClaimDto.from(claim, false));
        return PageResponse.from(claims);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClaimDto> getAllClaims(ClaimStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<Claim> pageResult = (status != null)
                ? claimRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : claimRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PageResponse.from(pageResult.map(claim -> ClaimDto.from(claim, true)));
    }

    @Transactional
    public ClaimDto forwardClaimToAdmin(Long claimId, ClaimReviewRequest request, User moderator) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with ID: " + claimId));

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BadRequestException("Only pending claims can be forwarded to administrators");
        }

        claim.setStatus(ClaimStatus.FORWARDED);
        claim.setForwardedBy(moderator);
        claim.setModeratorRemarks(request != null && StringUtils.hasText(request.getRemarks())
                ? request.getRemarks().trim() : "Forwarded by moderator for final verification");
        Claim saved = claimRepository.save(claim);

        auditLogService.log(moderator, "CLAIM_FORWARDED", "Claim", saved.getId(),
                "Moderator forwarded claim " + saved.getClaimReferenceId() + " to administrators");

        return ClaimDto.from(saved, true);
    }

    @Transactional
    public ClaimDto approveClaim(Long claimId, ClaimReviewRequest request, User admin) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with ID: " + claimId));

        if (claim.getClaimant() != null && claim.getClaimant().getId().equals(admin.getId())) {
            throw new ForbiddenException("Administrators cannot approve their own ownership claims");
        }
        if (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new BadRequestException("Claim has already been finalized with status: " + claim.getStatus());
        }

        Item item = claim.getItem();
        if (item.getStatus() == ItemStatus.CLAIM_APPROVED || item.getStatus() == ItemStatus.RECOVERED) {
            throw new ConflictException("Another claim has already been approved for this item");
        }

        claim.setStatus(ClaimStatus.APPROVED);
        claim.setReviewedBy(admin);
        claim.setReviewRemarks(request != null && StringUtils.hasText(request.getRemarks())
                ? request.getRemarks().trim() : "Ownership verified and approved");
        claim.setReviewedAt(LocalDateTime.now());
        Claim savedClaim = claimRepository.save(claim);

        item.setStatus(ItemStatus.CLAIM_APPROVED);
        itemRepository.save(item);

        // Reject other competing pending/forwarded claims for the same item
        List<Claim> otherClaims = claimRepository.findByItemIdAndStatusIn(
                item.getId(), List.of(ClaimStatus.PENDING, ClaimStatus.FORWARDED));
        for (Claim other : otherClaims) {
            if (!other.getId().equals(savedClaim.getId())) {
                other.setStatus(ClaimStatus.REJECTED);
                other.setReviewedBy(admin);
                other.setReviewRemarks("Another ownership claim was verified and approved for this item.");
                other.setReviewedAt(LocalDateTime.now());
                claimRepository.save(other);

                notificationService.notifyUser(
                        other.getClaimant(),
                        "Claim Rejected",
                        "Your claim " + other.getClaimReferenceId() + " for \"" + item.getItemName()
                                + "\" was rejected because another claim was verified.",
                        "CLAIM_REJECTED",
                        other.getClaimReferenceId()
                );
            }
        }

        // Create Recovery tracking entry
        if (recoveryRepository.findByItemId(item.getId()).isEmpty()) {
            Recovery recovery = new Recovery();
            recovery.setItem(item);
            recovery.setClaimant(savedClaim.getClaimant());
            recovery.setRecoveryStatus(RecoveryStatus.AWAITING_HANDOVER);
            recovery.setConfirmationDetails("Claim approved. Awaiting physical handover verification.");
            recoveryRepository.save(recovery);
        }

        auditLogService.log(admin, "CLAIM_APPROVED", "Claim", savedClaim.getId(),
                "Approved claim " + savedClaim.getClaimReferenceId() + " for item " + item.getReferenceId());

        notificationService.notifyUser(
                savedClaim.getClaimant(),
                "Ownership Claim Approved",
                "Congratulations! Your claim " + savedClaim.getClaimReferenceId() + " for \""
                        + item.getItemName() + "\" (" + item.getReferenceId()
                        + ") has been approved. Please collect your item from "
                        + (StringUtils.hasText(item.getStorageLocation()) ? item.getStorageLocation() : "the Lost & Found Desk") + ".",
                "CLAIM_APPROVED",
                savedClaim.getClaimReferenceId()
        );

        if (item.getReportedBy() != null) {
            notificationService.notifyUser(
                    item.getReportedBy(),
                    "Item Status Updated",
                    "The item \"" + item.getItemName() + "\" (" + item.getReferenceId()
                            + ") has an approved ownership claim and is ready for handover.",
                    "STATUS_CHANGED",
                    item.getReferenceId()
            );
        }

        return ClaimDto.from(savedClaim, true);
    }

    @Transactional
    public ClaimDto rejectClaim(Long claimId, ClaimReviewRequest request, User admin) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found with ID: " + claimId));

        if (claim.getStatus() == ClaimStatus.APPROVED || claim.getStatus() == ClaimStatus.REJECTED) {
            throw new BadRequestException("Claim has already been finalized with status: " + claim.getStatus());
        }

        String remarks = (request != null && StringUtils.hasText(request.getRemarks()))
                ? request.getRemarks().trim()
                : "Submitted ownership details could not be verified against item records.";

        claim.setStatus(ClaimStatus.REJECTED);
        claim.setReviewedBy(admin);
        claim.setReviewRemarks(remarks);
        claim.setReviewedAt(LocalDateTime.now());
        Claim savedClaim = claimRepository.save(claim);

        Item item = claim.getItem();
        List<Claim> remainingActive = claimRepository.findByItemIdAndStatusIn(
                item.getId(), List.of(ClaimStatus.PENDING, ClaimStatus.FORWARDED));
        if (remainingActive.isEmpty() && item.getStatus() == ItemStatus.CLAIM_PENDING) {
            item.setStatus(ItemStatus.CLAIM_REJECTED);
            itemRepository.save(item);
        }

        auditLogService.log(admin, "CLAIM_REJECTED", "Claim", savedClaim.getId(),
                "Rejected claim " + savedClaim.getClaimReferenceId() + ". Reason: " + remarks);

        notificationService.notifyUser(
                savedClaim.getClaimant(),
                "Ownership Claim Rejected",
                "Your claim " + savedClaim.getClaimReferenceId() + " for \"" + item.getItemName()
                        + "\" was rejected. Remarks: " + remarks,
                "CLAIM_REJECTED",
                savedClaim.getClaimReferenceId()
        );

        return ClaimDto.from(savedClaim, true);
    }

    private String generateUniqueClaimReferenceId() {
        String candidate;
        do {
            candidate = ReferenceIdGenerator.generate("CLM");
        } while (claimRepository.existsByClaimReferenceId(candidate));
        return candidate;
    }
}
