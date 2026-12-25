package com.securedevops.dto;

public class ConnectionTestResultDto {
    private String toolName;
    private boolean success;
    private String status; // CONNECTED, MOCK_FALLBACK, FAILED
    private String message;
    private String endpoint;
    private long latencyMs;

    public ConnectionTestResultDto() {
    }

    public ConnectionTestResultDto(String toolName, boolean success, String status, String message, String endpoint, long latencyMs) {
        this.toolName = toolName;
        this.success = success;
        this.status = status;
        this.message = message;
        this.endpoint = endpoint;
        this.latencyMs = latencyMs;
    }

    public String getToolName() { return toolName; }
    public void setToolName(String toolName) { this.toolName = toolName; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }

    public long getLatencyMs() { return latencyMs; }
    public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
}
