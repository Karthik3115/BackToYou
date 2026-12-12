package com.smartlostfound.service;

import com.smartlostfound.dto.request.RecoveryConfirmRequest;
import com.smartlostfound.dto.response.PageResponse;
import com.smartlostfound.dto.response.RecoveryDto;
import com.smartlostfound.entity.*;
import com.smartlostfound.exception.BadRequestException;
import com.smartlostfound.exception.ForbiddenException;
import com.smartlostfound.exception.ResourceNotFoundException;
import com.smartlostfound.repository.ItemRepository;
import com.smartlostfound.repository.RecoveryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class RecoveryService {

    private final RecoveryRepository recoveryRepository;
    private final ItemRepository itemRepository;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;

    public RecoveryService(RecoveryRepository recoveryRepository,
                           ItemRepository itemRepository,
                           NotificationService notificationService,
                           AuditLogService auditLogService) {
        this.recoveryRepository = recoveryRepository;
        this.itemRepository = itemRepository;
        this.notificationService = notificationService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public RecoveryDto verifyHandover(Long itemId, RecoveryConfirmRequest request, User admin) {
        Recovery recovery = recoveryRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery record not found for item ID: " + itemId));

        Item item = recovery.getItem();
        if (item.getStatus() != ItemStatus.CLAIM_APPROVED && item.getStatus() != ItemStatus.RECOVERED) {
            throw new BadRequestException("Handover can only be verified after a claim is approved");
        }

        recovery.setHandedOverBy(admin);
        recovery.setRecoveryDate(LocalDateTime.now());
        if (recovery.getRecoveryStatus() == RecoveryStatus.AWAITING_HANDOVER) {
            recovery.setRecoveryStatus(RecoveryStatus.HANDED_OVER);
        }
        if (request != null && StringUtils.hasText(request.getConfirmationDetails())) {
            recovery.setConfirmationDetails(request.getConfirmationDetails().trim());
        } else {
            recovery.setConfirmationDetails("Physical handover verified by administrator.");
        }

        item.setStatus(ItemStatus.RECOVERED);
        itemRepository.save(item);
        Recovery saved = recoveryRepository.save(recovery);

        auditLogService.log(admin, "ITEM_HANDOVER_VERIFIED", "Recovery", saved.getId(),
                "Verified handover for item " + item.getReferenceId() + " to " + recovery.getClaimant().getEmail());

        notificationService.notifyUser(
                recovery.getClaimant(),
                "Item Marked as Recovered",
                "Handover of \"" + item.getItemName() + "\" (" + item.getReferenceId()
                        + ") has been verified. Please confirm successful collection in Recovery Tracking.",
                "ITEM_RECOVERED",
                item.getReferenceId()
        );

        if (item.getReportedBy() != null) {
            notificationService.notifyUser(
                    item.getReportedBy(),
                    "Found Item Recovered",
                    "Item \"" + item.getItemName() + "\" (" + item.getReferenceId()
                            + ") has been handed over to its verified owner.",
                    "ITEM_RECOVERED",
                    item.getReferenceId()
            );
        }

        return RecoveryDto.from(saved);
    }

    @Transactional
    public RecoveryDto confirmCollection(Long itemId, RecoveryConfirmRequest request, User actor) {
        Recovery recovery = recoveryRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery record not found for item ID: " + itemId));

        boolean isClaimant = recovery.getClaimant().getId().equals(actor.getId());
        boolean isAdmin = actor.getRole() == Role.ADMIN;

        if (!isClaimant && !isAdmin) {
            throw new ForbiddenException("You are not authorized to confirm recovery for this item");
        }

        if (isAdmin && !isClaimant && recovery.getRecoveryStatus() == RecoveryStatus.AWAITING_HANDOVER) {
            return verifyHandover(itemId, request, actor);
        }

        if (!isClaimant) {
            throw new ForbiddenException("Only the verified claimant can confirm personal collection");
        }

        Item item = recovery.getItem();
        if (item.getStatus() != ItemStatus.RECOVERED && item.getStatus() != ItemStatus.CLAIM_APPROVED) {
            throw new BadRequestException("Item is not ready for collection confirmation");
        }

        recovery.setOwnerConfirmed(true);
        recovery.setOwnerConfirmedAt(LocalDateTime.now());
        if (recovery.getRecoveryDate() == null) {
            recovery.setRecoveryDate(LocalDateTime.now());
        }
        recovery.setRecoveryStatus(RecoveryStatus.CONFIRMED_BY_OWNER);
        if (request != null && StringUtils.hasText(request.getConfirmationDetails())) {
            recovery.setConfirmationDetails(request.getConfirmationDetails().trim());
        }

        item.setStatus(ItemStatus.RECOVERED);
        itemRepository.save(item);
        Recovery saved = recoveryRepository.save(recovery);

        auditLogService.log(actor, "RECOVERY_CONFIRMED_BY_OWNER", "Recovery", saved.getId(),
                "Owner confirmed collection of item " + item.getReferenceId());

        return RecoveryDto.from(saved);
    }

    @Transactional
    public RecoveryDto closeRecovery(Long itemId, User admin) {
        Recovery recovery = recoveryRepository.findByItemId(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Recovery record not found for item ID: " + itemId));
        Item item = recovery.getItem();
        recovery.setRecoveryStatus(RecoveryStatus.CLOSED);
        item.setStatus(ItemStatus.CLOSED);
        itemRepository.save(item);
        Recovery saved = recoveryRepository.save(recovery);

        auditLogService.log(admin, "RECOVERY_CLOSED", "Recovery", saved.getId(),
                "Closed recovery case for item " + item.getReferenceId());
        return RecoveryDto.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<RecoveryDto> getMyRecoveries(Long userId, int page, int size) {
        Page<RecoveryDto> recoveries = recoveryRepository
                .findByClaimantIdOrderByUpdatedAtDesc(userId, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)))
                .map(RecoveryDto::from);
        return PageResponse.from(recoveries);
    }

    @Transactional(readOnly = true)
    public PageResponse<RecoveryDto> getAllRecoveries(int page, int size) {
        Page<RecoveryDto> recoveries = recoveryRepository
                .findAllByOrderByUpdatedAtDesc(PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50)))
                .map(RecoveryDto::from);
        return PageResponse.from(recoveries);
    }
}
