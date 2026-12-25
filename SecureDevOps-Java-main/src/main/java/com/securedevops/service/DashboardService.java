package com.securedevops.service;

import com.securedevops.dto.DashboardSummaryDto;
import com.securedevops.dto.ProjectComplianceDto;
import com.securedevops.entity.*;
import com.securedevops.repository.*;
import com.securedevops.security.SecurityUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DashboardService {

    private final ProjectRepository projectRepository;
    private final SecurityFindingRepository findingRepository;
    private final SecurityScanRepository scanRepository;
    private final PipelineBuildRepository buildRepository;
    private final DeploymentRepository deploymentRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    public DashboardService(ProjectRepository projectRepository,
                            SecurityFindingRepository findingRepository,
                            SecurityScanRepository scanRepository,
                            PipelineBuildRepository buildRepository,
                            DeploymentRepository deploymentRepository,
                            AuditLogRepository auditLogRepository,
                            UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.findingRepository = findingRepository;
        this.scanRepository = scanRepository;
        this.buildRepository = buildRepository;
        this.deploymentRepository = deploymentRepository;
        this.auditLogRepository = auditLogRepository;
        this.userRepository = userRepository;
    }

    public DashboardSummaryDto getDashboardSummary() {
        DashboardSummaryDto summary = new DashboardSummaryDto();

        boolean scoped = SecurityUtils.shouldScopeToCurrentUser();
        String currentUsername = SecurityUtils.getCurrentUsername().orElse("");

        long critical;
        long high;
        long medium;
        long low;
        long resolved;
        long runningContainers;
        List<Object[]> owaspCounts;

        if (scoped) {
            summary.setTotalProjects(projectRepository.countByCreatedBy(currentUsername));
            critical = findingRepository.countByProjectCreatedByAndSeverity(currentUsername, Severity.CRITICAL);
            high = findingRepository.countByProjectCreatedByAndSeverity(currentUsername, Severity.HIGH);
            medium = findingRepository.countByProjectCreatedByAndSeverity(currentUsername, Severity.MEDIUM);
            low = findingRepository.countByProjectCreatedByAndSeverity(currentUsername, Severity.LOW);
            resolved = findingRepository.countByProjectCreatedByAndStatus(currentUsername, FindingStatus.RESOLVED);
            runningContainers = deploymentRepository.countByProjectCreatedByAndStatus(currentUsername, DeploymentStatus.RUNNING);
            owaspCounts = findingRepository.countGroupByOwaspCategoryForUser(currentUsername);
        } else {
            summary.setTotalProjects(projectRepository.count());
            critical = findingRepository.countBySeverity(Severity.CRITICAL);
            high = findingRepository.countBySeverity(Severity.HIGH);
            medium = findingRepository.countBySeverity(Severity.MEDIUM);
            low = findingRepository.countBySeverity(Severity.LOW);
            resolved = findingRepository.countByStatus(FindingStatus.RESOLVED);
            runningContainers = deploymentRepository.countByStatus(DeploymentStatus.RUNNING);
            owaspCounts = findingRepository.countGroupByOwaspCategory();
        }

        summary.setCriticalCount(critical);
        summary.setHighCount(high);
        summary.setMediumCount(medium);
        summary.setLowCount(low);
        summary.setTotalVulnerabilities(critical + high + medium + low);
        summary.setResolvedCount(resolved);
        summary.setRunningContainers(runningContainers);

        // Severity Distribution Map for Chart.js
        Map<String, Long> severityMap = new LinkedHashMap<>();
        severityMap.put("CRITICAL", critical);
        severityMap.put("HIGH", high);
        severityMap.put("MEDIUM", medium);
        severityMap.put("LOW", low);
        summary.setSeverityDistribution(severityMap);

        // OWASP Top 10 Distribution Map for Chart.js
        Map<String, Long> owaspMap = new LinkedHashMap<>();
        for (Object[] row : owaspCounts) {
            if (row[0] != null) {
                owaspMap.put((String) row[0], (Long) row[1]);
            }
        }
        summary.setOwaspDistribution(owaspMap);

        return summary;
    }

    public List<Project> getProjectsOverview() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return projectRepository.findByCreatedByOrderByCreatedAtDesc(SecurityUtils.getCurrentUsername().orElse(""));
        }
        return projectRepository.findAll();
    }

    public List<SecurityScan> getRecentScans(int limit) {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return scanRepository.findByProjectCreatedByOrderByStartedAtDesc(
                    SecurityUtils.getCurrentUsername().orElse(""), PageRequest.of(0, limit));
        }
        return scanRepository.findAllByOrderByStartedAtDesc(PageRequest.of(0, limit));
    }

    public List<PipelineBuild> getRecentBuilds(int limit) {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return buildRepository.findByProjectCreatedByOrderByStartTimeDesc(
                    SecurityUtils.getCurrentUsername().orElse(""), PageRequest.of(0, limit));
        }
        return buildRepository.findAllByOrderByStartTimeDesc(PageRequest.of(0, limit));
    }

    public List<AuditLog> getRecentAuditLogs(int limit) {
        return auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, limit));
    }

    public List<User> getAllRegisteredUsers() {
        return userRepository.findAll();
    }

    public long getTotalAuditEventsCount() {
        return auditLogRepository.count();
    }

    public List<ProjectComplianceDto> getProjectComplianceMatrix() {
        List<Project> projects = projectRepository.findAll();
        List<ProjectComplianceDto> matrix = new ArrayList<>();
        for (Project p : projects) {
            List<SecurityFinding> findings = findingRepository.findByProjectId(p.getId());
            long openCritHigh = findings.stream()
                    .filter(f -> f.getStatus() == FindingStatus.OPEN
                            && (f.getSeverity() == Severity.CRITICAL || f.getSeverity() == Severity.HIGH))
                    .count();
            long openTotal = findings.stream().filter(f -> f.getStatus() == FindingStatus.OPEN).count();
            long resolved = findings.stream().filter(f -> f.getStatus() == FindingStatus.RESOLVED).count();
            long total = findings.size();
            long rate = total > 0 ? Math.round((resolved * 100.0) / total) : 100L;
            String status = openCritHigh == 0 ? "COMPLIANT" : (openCritHigh >= 2 ? "AT_RISK" : "NEEDS_REVIEW");

            matrix.add(new ProjectComplianceDto(
                    p.getId(),
                    p.getName(),
                    p.getCreatedBy() != null ? p.getCreatedBy() : "admin",
                    p.getTechnology() != null ? p.getTechnology() : "N/A",
                    openCritHigh,
                    openTotal,
                    resolved,
                    rate,
                    status
            ));
        }
        return matrix;
    }
}
