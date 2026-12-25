package com.securedevops.dto;

import jakarta.validation.constraints.NotBlank;

public class ResolveFindingDto {
    private String findingId;

    @NotBlank(message = "Resolution notes are required when marking a finding as resolved")
    private String resolutionNotes;

    public ResolveFindingDto() {
    }

    public String getFindingId() { return findingId; }
    public void setFindingId(String findingId) { this.findingId = findingId; }

    public String getResolutionNotes() { return resolutionNotes; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
}
