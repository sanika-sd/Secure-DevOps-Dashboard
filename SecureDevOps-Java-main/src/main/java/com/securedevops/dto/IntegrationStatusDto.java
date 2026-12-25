package com.securedevops.dto;

public class IntegrationStatusDto {
    private String toolName;
    private String status; // CONNECTED, DISCONNECTED, DEMO_MODE, MOCK_ACTIVE
    private String url;
    private String details;
    private boolean configured;

    public IntegrationStatusDto() {
    }

    public IntegrationStatusDto(String toolName, String status, String url, String details, boolean configured) {
        this.toolName = toolName;
        this.status = status;
        this.url = url;
        this.details = details;
        this.configured = configured;
    }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public boolean isConfigured() { return configured; }
    public void setConfigured(boolean configured) { this.configured = configured; }
}
