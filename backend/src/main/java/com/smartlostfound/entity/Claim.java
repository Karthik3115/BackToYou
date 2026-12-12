package com.smartlostfound.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "claims", indexes = {
        @Index(name = "idx_claims_reference_id", columnList = "claim_reference_id", unique = true),
        @Index(name = "idx_claims_status", columnList = "status"),
        @Index(name = "idx_claims_item_claimant", columnList = "item_id, claimant_id")
})
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "claim_reference_id", nullable = false, unique = true, length = 32)
    private String claimReferenceId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "claimant_id", nullable = false)
    private User claimant;

    @Column(name = "ownership_reason", nullable = false, columnDefinition = "TEXT")
    private String ownershipReason;

    @Column(name = "approximate_purchase_date")
    private LocalDate approximatePurchaseDate;

    @Column(name = "identifying_details", nullable = false, columnDefinition = "TEXT")
    private String identifyingDetails;

    @Column(name = "supporting_document_path", length = 255)
    private String supportingDocumentPath;

    @Column(name = "contact_details", nullable = false, length = 160)
    private String contactDetails;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ClaimStatus status = ClaimStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_id")
    private User reviewedBy;

    @Column(name = "review_remarks", columnDefinition = "TEXT")
    private String reviewRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forwarded_by_id")
    private User forwardedBy;

    @Column(name = "moderator_remarks", columnDefinition = "TEXT")
    private String moderatorRemarks;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    public Claim() {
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

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public User getClaimant() {
        return claimant;
    }

    public void setClaimant(User claimant) {
        this.claimant = claimant;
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

    public User getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getReviewRemarks() {
        return reviewRemarks;
    }

    public void setReviewRemarks(String reviewRemarks) {
        this.reviewRemarks = reviewRemarks;
    }

    public User getForwardedBy() {
        return forwardedBy;
    }

    public void setForwardedBy(User forwardedBy) {
        this.forwardedBy = forwardedBy;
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
