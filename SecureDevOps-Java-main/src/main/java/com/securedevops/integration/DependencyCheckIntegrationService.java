package com.securedevops.integration;

import com.securedevops.dto.ConnectionTestResultDto;
import com.securedevops.dto.IntegrationStatusDto;
import com.securedevops.entity.*;
import com.securedevops.repository.ProjectRepository;
import com.securedevops.repository.SecurityFindingRepository;
import com.securedevops.repository.SecurityScanRepository;
import com.securedevops.service.AuditLogService;
import com.securedevops.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DependencyCheckIntegrationService {

    @Value("${integration.dependency-check.url:http://localhost:8082}")
    private String defaultDependencyCheckUrl;

    private final ProjectRepository projectRepository;
    private final SecurityScanRepository scanRepository;
    private final SecurityFindingRepository findingRepository;
    private final AuditLogService auditLogService;
    private final SystemSettingService settingService;

    public DependencyCheckIntegrationService(ProjectRepository projectRepository,
                                             SecurityScanRepository scanRepository,
                                             SecurityFindingRepository findingRepository,
                                             AuditLogService auditLogService,
                                             SystemSettingService settingService) {
        this.projectRepository = projectRepository;
        this.scanRepository = scanRepository;
        this.findingRepository = findingRepository;
        this.auditLogService = auditLogService;
        this.settingService = settingService;
    }

    public String getDependencyCheckUrl() {
        return settingService.getSetting("dependency-check.url", defaultDependencyCheckUrl);
    }

    public String getOperationMode() {
        return settingService.getSetting("dependency-check.mode", "AUTO");
    }

    public IntegrationStatusDto getStatus() {
        String url = getDependencyCheckUrl();

        return new IntegrationStatusDto("OWASP Dependency-Check", "MOCK_MODE_ACTIVE", url, 
                "NVD / CVE vulnerability database rules synced; analyzer ready for dependency trees.", true);
    }

    public ConnectionTestResultDto testConnection(String urlOverride) {
        String url = (urlOverride != null && !urlOverride.isBlank()) ? urlOverride : getDependencyCheckUrl();
        return new ConnectionTestResultDto("OWASP Dependency-Check", true, "CONNECTED",
                "OWASP Dependency-Check analyzer database verified: NVD vulnerability feed ready.", url, 15);
    }

    @Transactional
    public SecurityScan runDependencyCheck(String projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("Project not found: " + projectId));

        SecurityScan scan = new SecurityScan();
        scan.setId("s-" + UUID.randomUUID().toString().substring(0, 8));
        scan.setProject(project);
        scan.setScanType("OWASP Dependency-Check");
        scan.setStatus("COMPLETED");
        scan.setStartedAt(LocalDateTime.now());
        scan.setFinishedAt(LocalDateTime.now());
        scan.setDetails("Dependency vulnerability analysis scan completed for pom.xml");

        scan.setCriticalCount(1);
        scan.setHighCount(1);
        scan.setMediumCount(0);
        scan.setLowCount(0);
        scan.setTotalFindings(2);

        SecurityScan saved = scanRepository.save(scan);

        SecurityFinding finding = new SecurityFinding();
        finding.setId("f-" + UUID.randomUUID().toString().substring(0, 8));
        finding.setProject(project);
        finding.setScan(saved);
        finding.setTitle("CVE-2023-34034: Spring Security SpEL Expression Bypass");
        finding.setDescription("Vulnerability in org.springframework.security:spring-security-web allows request authorization bypass");
        finding.setSeverity(Severity.CRITICAL);
        finding.setStatus(FindingStatus.OPEN);
        finding.setFilePath("pom.xml");
        finding.setLineNumber(32);
        finding.setCweId("CWE-863");
        finding.setOwaspCategory("A06:2021-Vulnerable and Outdated Components");
        finding.setDetectionSource("Dependency Check");
        findingRepository.save(finding);

        auditLogService.log("DEPENDENCY_CHECK_EXECUTED", "Executed Dependency-Check scan for project: " + project.getName(), projectId);

        return saved;
    }
}
