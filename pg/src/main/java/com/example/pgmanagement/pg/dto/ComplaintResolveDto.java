package com.example.pgmanagement.pg.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ComplaintResolveDto {

    @NotBlank(message = "Resolution notes are required")
    @Size(max = 500, message = "Resolution notes must not exceed 500 characters")
    private String resolutionNotes;

    // Constructors
    public ComplaintResolveDto() {
    }

    public ComplaintResolveDto(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    // Getters & Setters
    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }
}
