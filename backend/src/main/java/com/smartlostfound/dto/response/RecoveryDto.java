package com.smartlostfound.dto.response;

import com.smartlostfound.entity.ItemStatus;
import com.smartlostfound.entity.Recovery;
import com.smartlostfound.entity.RecoveryStatus;

import java.time.LocalDateTime;

public class RecoveryDto {
    private Long id;
    private Long itemId;
    private String itemReferenceId;
    private String itemName;
    private String itemCategory;
    private String itemLocation;
    private String itemImagePath;
    private ItemStatus itemStatus;
    private LocalDateTime itemReportedAt;
    private Long claimantId;
    private String claimantName;
    private String claimantEmail;
    private String handedOverByName;
    private LocalDateTime recoveryDate;
    private RecoveryStatus recoveryStatus;
    private String confirmationDetails;
    private boolean ownerConfirmed;
    private LocalDateTime ownerConfirmedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RecoveryDto from(Recovery recovery) {
        RecoveryDto dto = new RecoveryDto();
        dto.setId(recovery.getId());
        if (recovery.getItem() != null) {
            dto.setItemId(recovery.getItem().getId());
            dto.setItemReferenceId(recovery.getItem().getReferenceId());
            dto.setItemName(recovery.getItem().getItemName());
            dto.setItemCategory(recovery.getItem().getCategory());
            dto.setItemLocation(recovery.getItem().getLocation());
            dto.setItemImagePath(recovery.getItem().getImagePath());
            dto.setItemStatus(recovery.getItem().getStatus());
            dto.setItemReportedAt(recovery.getItem().getCreatedAt());
        }
        if (recovery.getClaimant() != null) {
            dto.setClaimantId(recovery.getClaimant().getId());
            dto.setClaimantName(recovery.getClaimant().getFullName());
            dto.setClaimantEmail(recovery.getClaimant().getEmail());
        }
        if (recovery.getHandedOverBy() != null) {
            dto.setHandedOverByName(recovery.getHandedOverBy().getFullName());
        }
        dto.setRecoveryDate(recovery.getRecoveryDate());
        dto.setRecoveryStatus(recovery.getRecoveryStatus());
        dto.setConfirmationDetails(recovery.getConfirmationDetails());
        dto.setOwnerConfirmed(recovery.isOwnerConfirmed());
        dto.setOwnerConfirmedAt(recovery.getOwnerConfirmedAt());
        dto.setCreatedAt(recovery.getCreatedAt());
        dto.setUpdatedAt(recovery.getUpdatedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public String getItemReferenceId() {
        return itemReferenceId;
    }

    public void setItemReferenceId(String itemReferenceId) {
        this.itemReferenceId = itemReferenceId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getItemCategory() {
        return itemCategory;
    }

    public void setItemCategory(String itemCategory) {
        this.itemCategory = itemCategory;
    }

    public String getItemLocation() {
        return itemLocation;
    }

    public void setItemLocation(String itemLocation) {
        this.itemLocation = itemLocation;
    }

    public String getItemImagePath() {
        return itemImagePath;
    }

    public void setItemImagePath(String itemImagePath) {
        this.itemImagePath = itemImagePath;
    }

    public ItemStatus getItemStatus() {
        return itemStatus;
    }

    public void setItemStatus(ItemStatus itemStatus) {
        this.itemStatus = itemStatus;
    }

    public LocalDateTime getItemReportedAt() {
        return itemReportedAt;
    }

    public void setItemReportedAt(LocalDateTime itemReportedAt) {
        this.itemReportedAt = itemReportedAt;
    }

    public Long getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(Long claimantId) {
        this.claimantId = claimantId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getClaimantEmail() {
        return claimantEmail;
    }

    public void setClaimantEmail(String claimantEmail) {
        this.claimantEmail = claimantEmail;
    }

    public String getHandedOverByName() {
        return handedOverByName;
    }

    public void setHandedOverByName(String handedOverByName) {
        this.handedOverByName = handedOverByName;
    }

    public LocalDateTime getRecoveryDate() {
        return recoveryDate;
    }

    public void setRecoveryDate(LocalDateTime recoveryDate) {
        this.recoveryDate = recoveryDate;
    }

    public RecoveryStatus getRecoveryStatus() {
        return recoveryStatus;
    }

    public void setRecoveryStatus(RecoveryStatus recoveryStatus) {
        this.recoveryStatus = recoveryStatus;
    }

    public String getConfirmationDetails() {
        return confirmationDetails;
    }

    public void setConfirmationDetails(String confirmationDetails) {
        this.confirmationDetails = confirmationDetails;
    }

    public boolean isOwnerConfirmed() {
        return ownerConfirmed;
    }

    public void setOwnerConfirmed(boolean ownerConfirmed) {
        this.ownerConfirmed = ownerConfirmed;
    }

    public LocalDateTime getOwnerConfirmedAt() {
        return ownerConfirmedAt;
    }

    public void setOwnerConfirmedAt(LocalDateTime ownerConfirmedAt) {
        this.ownerConfirmedAt = ownerConfirmedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
