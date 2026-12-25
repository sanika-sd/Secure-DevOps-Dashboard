package com.securedevops.dto;

public class ProjectComplianceDto {
    private String projectId;
    private String projectName;
    private String owner;
    private String technology;
    private long openCriticalAndHigh;
    private long openTotal;
    private long resolvedCount;
    private long remediationRate;
    private String complianceStatus;

    public ProjectComplianceDto(String projectId,
                                String projectName,
                                String owner,
                                String technology,
                                long openCriticalAndHigh,
                                long openTotal,
                                long resolvedCount,
                                long remediationRate,
                                String complianceStatus) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.owner = owner;
        this.technology = technology;
        this.openCriticalAndHigh = openCriticalAndHigh;
        this.openTotal = openTotal;
        this.resolvedCount = resolvedCount;
        this.remediationRate = remediationRate;
        this.complianceStatus = complianceStatus;
    }

    public String getProjectId() { return projectId; }
    public String getProjectName() { return projectName; }
    public String getOwner() { return owner; }
    public String getTechnology() { return technology; }
    public long getOpenCriticalAndHigh() { return openCriticalAndHigh; }
    public long getOpenTotal() { return openTotal; }
    public long getResolvedCount() { return resolvedCount; }
    public long getRemediationRate() { return remediationRate; }
    public String getComplianceStatus() { return complianceStatus; }
}
