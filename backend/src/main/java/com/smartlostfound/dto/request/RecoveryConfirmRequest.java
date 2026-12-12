package com.smartlostfound.dto.request;

import jakarta.validation.constraints.Size;

public class RecoveryConfirmRequest {
    @Size(max = 2000)
    private String confirmationDetails;

    public String getConfirmationDetails() {
        return confirmationDetails;
    }

    public void setConfirmationDetails(String confirmationDetails) {
        this.confirmationDetails = confirmationDetails;
    }
}
