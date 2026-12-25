package com.securedevops.dto;

import java.util.HashMap;
import java.util.Map;

public class DashboardSummaryDto {

    private long totalProjects;
    private long totalVulnerabilities;
    private long criticalCount;
    private long highCount;
    private long mediumCount;
    private long lowCount;
    private long resolvedCount;
    private long runningContainers;

    private Map<String, Long> severityDistribution = new HashMap<>();
    private Map<String, Long> owaspDistribution = new HashMap<>();

    public DashboardSummaryDto() {
    }

    public long getTotalProjects() { return totalProjects; }
    public void setTotalProjects(long totalProjects) { this.totalProjects = totalProjects; }

    public long getTotalVulnerabilities() { return totalVulnerabilities; }
    public void setTotalVulnerabilities(long totalVulnerabilities) { this.totalVulnerabilities = totalVulnerabilities; }

    public long getCriticalCount() { return criticalCount; }
    public void setCriticalCount(long criticalCount) { this.criticalCount = criticalCount; }

    public long getHighCount() { return highCount; }
    public void setHighCount(long highCount) { this.highCount = highCount; }

    public long getMediumCount() { return mediumCount; }
    public void setMediumCount(long mediumCount) { this.mediumCount = mediumCount; }

    public long getLowCount() { return lowCount; }
    public void setLowCount(long lowCount) { this.lowCount = lowCount; }

    public long getResolvedCount() { return resolvedCount; }
    public void setResolvedCount(long resolvedCount) { this.resolvedCount = resolvedCount; }

    public long getRunningContainers() { return runningContainers; }
    public void setRunningContainers(long runningContainers) { this.runningContainers = runningContainers; }

    public Map<String, Long> getSeverityDistribution() { return severityDistribution; }
    public void setSeverityDistribution(Map<String, Long> severityDistribution) { this.severityDistribution = severityDistribution; }

    public Map<String, Long> getOwaspDistribution() { return owaspDistribution; }
    public void setOwaspDistribution(Map<String, Long> owaspDistribution) { this.owaspDistribution = owaspDistribution; }
}
