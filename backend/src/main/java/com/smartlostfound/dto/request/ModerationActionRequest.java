package com.smartlostfound.dto.request;

import jakarta.validation.constraints.Size;

public class ModerationActionRequest {
    @Size(max = 500)
    private String notes;

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
