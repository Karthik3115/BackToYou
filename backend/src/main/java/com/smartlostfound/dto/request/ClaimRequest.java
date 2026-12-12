package com.smartlostfound.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class ClaimRequest {

    @NotBlank(message = "Item reference ID is required")
    private String itemReferenceId;

    @NotBlank(message = "Ownership explanation is required")
    @Size(min = 10, max = 2500, message = "Ownership explanation must be at least 10 characters")
    private String ownershipReason;

    @PastOrPresent(message = "Purchase date cannot be in the future")
    private LocalDate approximatePurchaseDate;

    @NotBlank(message = "Identifying characteristics are required")
    @Size(min = 5, max = 2500, message = "Identifying characteristics must be at least 5 characters")
    private String identifyingDetails;

    @NotBlank(message = "Contact details are required")
    @Size(max = 160)
    private String contactDetails;

    private String supportingDocumentPath;

    public String getItemReferenceId() {
        return itemReferenceId;
    }

    public void setItemReferenceId(String itemReferenceId) {
        this.itemReferenceId = itemReferenceId;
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

    public String getContactDetails() {
        return contactDetails;
    }

    public void setContactDetails(String contactDetails) {
        this.contactDetails = contactDetails;
    }

    public String getSupportingDocumentPath() {
        return supportingDocumentPath;
    }

    public void setSupportingDocumentPath(String supportingDocumentPath) {
        this.supportingDocumentPath = supportingDocumentPath;
    }
}
