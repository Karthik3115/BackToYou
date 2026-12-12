package com.smartlostfound.dto.request;

import jakarta.validation.constraints.Size;

public class ClaimReviewRequest {
    @Size(max = 2000)
    private String remarks;

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
