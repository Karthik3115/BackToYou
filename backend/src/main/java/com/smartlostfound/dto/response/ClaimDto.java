package com.smartlostfound.dto.response;

import com.smartlostfound.entity.Claim;
import com.smartlostfound.entity.ClaimStatus;
import com.smartlostfound.entity.ItemStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClaimDto {
    private Long id;
    private String claimReferenceId;
    private Long itemId;
    private String itemReferenceId;
    private String itemName;
    private String itemCategory;
    private String itemLocation;
    private String itemImagePath;
    private ItemStatus itemStatus;
    private String itemSensitiveDetails;
    private Long claimantId;
    private String claimantName;
    private String claimantEmail;
    private String ownershipReason;
    private LocalDate approximatePurchaseDate;
    private String identifyingDetails;
    private String supportingDocumentPath;
    private String contactDetails;
    private ClaimStatus status;
    private String reviewedByName;
    private String reviewRemarks;
    private String forwardedByName;
    private String moderatorRemarks;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;

    public static ClaimDto from(Claim claim, boolean includeItemSensitive) {
        ClaimDto dto = new ClaimDto();
        dto.setId(claim.getId());
        dto.setClaimReferenceId(claim.getClaimReferenceId());
        if (claim.getItem() != null) {
            dto.setItemId(claim.getItem().getId());
            dto.setItemReferenceId(claim.getItem().getReferenceId());
            dto.setItemName(claim.getItem().getItemName());
            dto.setItemCategory(claim.getItem().getCategory());
            dto.setItemLocation(claim.getItem().getLocation());
            dto.setItemImagePath(claim.getItem().getImagePath());
            dto.setItemStatus(claim.getItem().getStatus());
            if (includeItemSensitive) {
                dto.setItemSensitiveDetails(claim.getItem().getSensitiveDetails());
            }
        }
        if (claim.getClaimant() != null) {
            dto.setClaimantId(claim.getClaimant().getId());
            dto.setClaimantName(claim.getClaimant().getFullName());
            dto.setClaimantEmail(claim.getClaimant().getEmail());
        }
        dto.setOwnershipReason(claim.getOwnershipReason());
        dto.setApproximatePurchaseDate(claim.getApproximatePurchaseDate());
        dto.setIdentifyingDetails(claim.getIdentifyingDetails());
        dto.setSupportingDocumentPath(claim.getSupportingDocumentPath());
        dto.setContactDetails(claim.getContactDetails());
        dto.setStatus(claim.getStatus());
        if (claim.getReviewedBy() != null) {
            dto.setReviewedByName(claim.getReviewedBy().getFullName());
        }
        dto.setReviewRemarks(claim.getReviewRemarks());
        if (claim.getForwardedBy() != null) {
            dto.setForwardedByName(claim.getForwardedBy().getFullName());
        }
        dto.setModeratorRemarks(claim.getModeratorRemarks());
        dto.setCreatedAt(claim.getCreatedAt());
        dto.setReviewedAt(claim.getReviewedAt());
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClaimReferenceId() {
        return claimReferenceId;
    }

    public void setClaimReferenceId(String claimReferenceId) {
        this.claimReferenceId = claimReferenceId;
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

    public String getItemSensitiveDetails() {
        return itemSensitiveDetails;
    }

    public void setItemSensitiveDetails(String itemSensitiveDetails) {
        this.itemSensitiveDetails = itemSensitiveDetails;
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

    public String getOwnershipReason() {
        return ownershipReason;
    }

    public void setOwnershipReason(String ownershipReason) {
        this.ownershipReason = ownershipReason;
    }

    public LocalDate getApproximatePurchaseDate() {
        return approximatePurchaseDate;
    }

    public void setApproximatePurchaseDate(LocalDate approximatePurchaseDate) {
        this.approximatePurchaseDate = approximatePurchaseDate;
    }

    public String getIdentifyingDetails() {
        return identifyingDetails;
    }

    public void setIdentifyingDetails(String identifyingDetails) {
        this.identifyingDetails = identifyingDetails;
    }

    public String getSupportingDocumentPath() {
        return supportingDocumentPath;
    }

    public void setSupportingDocumentPath(String supportingDocumentPath) {
        this.supportingDocumentPath = supportingDocumentPath;
    }

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public String getForwardedByName() {
        return forwardedByName;
    }

    public void setForwardedByName(String forwardedByName) {
        this.forwardedByName = forwardedByName;
    }

    public String getModeratorRemarks() {
        return moderatorRemarks;
    }

    public void setModeratorRemarks(String moderatorRemarks) {
        this.moderatorRemarks = moderatorRemarks;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }
}
