package com.smartlostfound.service;

import com.smartlostfound.dto.response.ClaimDto;
import com.smartlostfound.dto.response.ItemDto;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.ClaimRepository;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.repository.UserRepository;
import com.smartlostfound.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ModeratorService {

    private final ItemRepository itemRepository;
    private final ClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final SecurityUtils securityUtils;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public ModeratorService(ItemRepository itemRepository,
                            ClaimRepository claimRepository,
                            UserRepository userRepository,
                            FileStorageService fileStorageService,
                            SecurityUtils securityUtils,
                            NotificationService notificationService,
                            AuditLogService auditLogService) {
        this.itemRepository = itemRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.securityUtils = securityUtils;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemDto> getReviewQueue(int page, int size) {
        Page<ItemDto> items = itemRepository
                .findByModerationStatusInOrderByCreatedAtDesc(
                        List.of(ModerationStatus.PENDING_REVIEW, ModerationStatus.FLAGGED),
                        PageRequest.of(page, size))
                .map(item -> ItemDto.from(item, true));
        return PageResponse.from(items);
    }

    @Transactional
    public ItemDto verifyItem(Long itemId, String notes) {
        User moderator = securityUtils.getCurrentUser();
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.setModerationStatus(ModerationStatus.VERIFIED);
        item.setModerationNotes(notes != null ? notes.trim() : "Verified by moderator");
        Item saved = itemRepository.save(item);

        auditLogService.log(moderator, "ITEM_VERIFIED", "Item", saved.getId(),
                "Moderator verified item " + saved.getReferenceId());
        return ItemDto.from(saved, true);
    }

    @Transactional
    public ItemDto flagItem(Long itemId, String notes) {
        User moderator = securityUtils.getCurrentUser();
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.setModerationStatus(ModerationStatus.FLAGGED);
        item.setModerationNotes((notes != null && !notes.isBlank())
                ? notes.trim()
                : "Flagged for suspicious or incomplete information");
        Item saved = itemRepository.save(item);

        auditLogService.log(moderator, "ITEM_FLAGGED", "Item", saved.getId(),
                "Moderator flagged item " + saved.getReferenceId() + ": " + saved.getModerationNotes());

        notificationService.notifyUser(
                saved.getReportedBy(),
                "Report Flagged for Review",
                "Your report \"" + saved.getItemName() + "\" (Ref: " + saved.getReferenceId()
                        + ") was flagged by a moderator: " + saved.getModerationNotes(),
                "STATUS_CHANGED",
                saved.getReferenceId()
        );

        return ItemDto.from(saved, true);
    }

    @Transactional
    public ItemDto removeItemContent(Long itemId, String notes) {
        User moderator = securityUtils.getCurrentUser();
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.setModerationStatus(ModerationStatus.REMOVED);
        item.setModerationNotes((notes != null && !notes.isBlank())
                ? notes.trim()
                : "Removed due to inappropriate content");
        Item saved = itemRepository.save(item);

        auditLogService.log(moderator, "ITEM_REMOVED_BY_MODERATOR", "Item", saved.getId(),
                "Moderator removed item " + saved.getReferenceId());

        notificationService.notifyUser(
                saved.getReportedBy(),
                "Report Removed by Moderator",
                "Your report \"" + saved.getItemName() + "\" (Ref: " + saved.getReferenceId()
                        + ") was removed: " + saved.getModerationNotes(),
                "STATUS_CHANGED",
                saved.getReferenceId()
        );

        return ItemDto.from(saved, true);
    }

    @Transactional
    public ItemDto removeInappropriateImage(Long itemId, String notes) {
        User moderator = securityUtils.getCurrentUser();
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        String oldImage = item.getImagePath();
        item.setImagePath(null);
        item.setModerationNotes((notes != null && !notes.isBlank())
                ? notes.trim()
                : "Image removed by moderator due to policy guidelines");
        Item saved = itemRepository.save(item);
        fileStorageService.deleteFileQuietly(oldImage);

        auditLogService.log(moderator, "ITEM_IMAGE_REMOVED", "Item", saved.getId(),
                "Moderator removed image from item " + saved.getReferenceId());

        notificationService.notifyUser(
                saved.getReportedBy(),
                "Item Image Removed",
                "The image attached to \"" + saved.getItemName() + "\" (Ref: " + saved.getReferenceId()
                        + ") was removed by a moderator. Please upload an appropriate photograph.",
                "STATUS_CHANGED",
                saved.getReferenceId()
        );

        return ItemDto.from(saved, true);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClaimDto> getPendingClaimsForReview(int page, int size) {
        Page<ClaimDto> claims = claimRepository
                .findByStatusOrderByCreatedAtDesc(ClaimStatus.PENDING, PageRequest.of(page, size))
                .map(claim -> ClaimDto.from(claim, true));
        return PageResponse.from(claims);
    }

    @Transactional
    public ClaimDto forwardClaimToAdmin(Long claimId, String remarks) {
        User moderator = securityUtils.getCurrentUser();
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim not found"));

        if (claim.getStatus() != ClaimStatus.PENDING) {
            throw new BadRequestException("Only PENDING claims can be forwarded to administrators");
        }

        claim.setStatus(ClaimStatus.FORWARDED);
        claim.setForwardedBy(moderator);
        claim.setModeratorRemarks((remarks != null && !remarks.isBlank())
                ? remarks.trim()
                : "Initial verification passed; forwarded to administrator for final decision");
        Claim saved = claimRepository.save(claim);

        auditLogService.log(moderator, "CLAIM_FORWARDED", "Claim", saved.getId(),
                "Moderator forwarded claim " + saved.getClaimReferenceId() + " to admin");

        for (User admin : userRepository.findByRole(Role.ADMIN)) {
            notificationService.notifyUser(
                    admin,
                    "Claim Forwarded for Approval",
                    "Moderator " + moderator.getFullName() + " forwarded claim "
                            + saved.getClaimReferenceId() + " for \"" + saved.getItem().getItemName() + "\".",
                    "CLAIM_SUBMITTED",
                    saved.getClaimReferenceId()
            );
        }

        return ClaimDto.from(saved, true);
    }
}
