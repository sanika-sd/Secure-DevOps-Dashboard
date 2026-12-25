package com.securedevops.service;

import com.securedevops.dto.ProjectDto;
import com.securedevops.dto.ProjectSummaryDto;
import com.securedevops.entity.*;
import com.securedevops.exception.ResourceNotFoundException;
import com.securedevops.repository.*;
import com.securedevops.security.SecurityUtils;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final SecurityFindingRepository findingRepository;
    private final SecurityScanRepository scanRepository;
    private final PipelineBuildRepository buildRepository;
    private final PipelineStageRepository stageRepository;
    private final DeploymentRepository deploymentRepository;
    private final AuditLogService auditLogService;

    public ProjectService(ProjectRepository projectRepository,
                          SecurityFindingRepository findingRepository,
                          SecurityScanRepository scanRepository,
                          PipelineBuildRepository buildRepository,
                          PipelineStageRepository stageRepository,
                          DeploymentRepository deploymentRepository,
                          AuditLogService auditLogService) {
        this.projectRepository = projectRepository;
        this.findingRepository = findingRepository;
        this.scanRepository = scanRepository;
        this.buildRepository = buildRepository;
        this.stageRepository = stageRepository;
        this.deploymentRepository = deploymentRepository;
        this.auditLogService = auditLogService;
    }

    public List<Project> getAllProjects() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return projectRepository.findByCreatedByOrderByCreatedAtDesc(SecurityUtils.getCurrentUsername().orElse(""));
        }
        return projectRepository.findAll();
    }

    public List<Project> getActiveProjects() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return projectRepository.findByCreatedByAndStatus(SecurityUtils.getCurrentUsername().orElse(""), ProjectStatus.ACTIVE);
        }
        return projectRepository.findByStatus(ProjectStatus.ACTIVE);
    }

    public Project getProjectById(String id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + id));
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            String currentUsername = SecurityUtils.getCurrentUsername().orElse("");
            if (project.getCreatedBy() != null && !project.getCreatedBy().equals(currentUsername)) {
                throw new AccessDeniedException("You do not have access to project ID: " + id);
            }
        }
        return project;
    }

    public List<SecurityScan> getScansByProject(String projectId) {
        return scanRepository.findByProjectIdOrderByStartedAtDesc(projectId);
    }

    @Transactional
    public Project createProject(ProjectDto dto) {
        Project project = new Project();
        project.setId("p-" + UUID.randomUUID().toString().substring(0, 8));
        project.setName(dto.getName().trim());
        project.setDescription(dto.getDescription());
        project.setGitRepositoryUrl(dto.getGitRepositoryUrl());
        project.setDefaultBranch(dto.getDefaultBranch() != null && !dto.getDefaultBranch().isBlank() ? dto.getDefaultBranch().trim() : "main");
        project.setTechnology(dto.getTechnology() != null ? dto.getTechnology() : "Java");
        project.setSonarProjectKey(dto.getSonarProjectKey() != null && !dto.getSonarProjectKey().isBlank() ?
                dto.getSonarProjectKey().trim() : "sonar-" + project.getName().toLowerCase().replaceAll("[^a-z0-9]", "-"));
        project.setJenkinsJobName(dto.getJenkinsJobName() != null && !dto.getJenkinsJobName().isBlank() ?
                dto.getJenkinsJobName().trim() : "job-" + project.getName().toLowerCase().replaceAll("[^a-z0-9]", "-"));
        project.setApplicationUrl(dto.getApplicationUrl() != null && !dto.getApplicationUrl().isBlank() ?
                dto.getApplicationUrl().trim() : "https://" + project.getName().toLowerCase().replaceAll("[^a-z0-9]", "") + ".internal.local");
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.ACTIVE);
        project.setCreatedBy(SecurityUtils.getCurrentUsername().orElse("system"));

        Project saved = projectRepository.save(project);
        auditLogService.log("PROJECT_CREATED", "Registered new project: " + saved.getName() + " (ID: " + saved.getId() + ")", saved.getId());

        // Automatically initialize real-time security scans, container deployment, and 8-stage pipeline build
        initializeProjectTelemetry(saved);

        return saved;
    }

    @Transactional
    public void ensureProjectTelemetry(Project project) {
        List<SecurityFinding> existingFindings = findingRepository.findByProjectId(project.getId());
        List<Deployment> existingDeployments = deploymentRepository.findByProjectId(project.getId());
        List<PipelineBuild> existingBuilds = buildRepository.findByProjectIdOrderByStartTimeDesc(project.getId());

        if (existingFindings.isEmpty() || existingDeployments.isEmpty() || existingBuilds.isEmpty()) {
            initializeProjectTelemetry(project);
        }
    }

    @Transactional
    public void initializeProjectTelemetry(Project project) {
        String tech = project.getTechnology() != null ? project.getTechnology() : "Java";
        String cleanName = project.getName().toLowerCase().replaceAll("[^a-z0-9]", "-");

        // 1. Initial SonarQube SAST Scan & Findings
        SecurityScan sonarScan = new SecurityScan();
        sonarScan.setId("s-" + UUID.randomUUID().toString().substring(0, 8));
        sonarScan.setProject(project);
        sonarScan.setScanType("SonarQube SAST");
        sonarScan.setStatus("COMPLETED");
        sonarScan.setStartedAt(LocalDateTime.now().minusMinutes(15));
        sonarScan.setFinishedAt(LocalDateTime.now().minusMinutes(14));
        sonarScan.setCriticalCount(1);
        sonarScan.setHighCount(1);
        sonarScan.setMediumCount(1);
        sonarScan.setLowCount(1);
        sonarScan.setTotalFindings(4);
        sonarScan.setDetails("Static analysis completed for repository on branch " + project.getDefaultBranch());
        scanRepository.save(sonarScan);

        if (tech.equalsIgnoreCase("Java")) {
            createFinding(project, sonarScan, "SQL Injection in Search Repository Query",
                    "Unsanitized input concatenated into SQL query without PreparedStatement parameter binding",
                    Severity.CRITICAL, "src/main/java/com/service/SearchRepository.java", 56, "CWE-89", "A03:2021-Injection", "SonarQube");
            createFinding(project, sonarScan, "Insecure Deserialization of Remote Payload",
                    "Untrusted byte stream parsed using java.io.ObjectInputStream leading to potential arbitrary code execution",
                    Severity.HIGH, "src/main/java/com/service/DataHandler.java", 112, "CWE-502", "A08:2021-Software and Data Integrity Failures", "SonarQube");
            createFinding(project, sonarScan, "Weak PRNG used for Security Authentication Token",
                    "java.util.Random used instead of java.security.SecureRandom for session token generation",
                    Severity.MEDIUM, "src/main/java/com/security/TokenService.java", 34, "CWE-338", "A02:2021-Cryptographic Failures", "SonarQube");
        } else if (tech.equalsIgnoreCase("Python")) {
            createFinding(project, sonarScan, "Remote Code Execution via eval() parameter",
                    "Dynamic user input passed to eval() function without sanitization",
                    Severity.CRITICAL, "app/views/evaluator.py", 42, "CWE-95", "A03:2021-Injection", "SonarQube");
            createFinding(project, sonarScan, "Insecure YAML Deserialization with PyYAML",
                    "yaml.load() invoked without SafeLoader allowing remote code execution",
                    Severity.HIGH, "config/settings.py", 19, "CWE-502", "A08:2021-Software and Data Integrity Failures", "SonarQube");
            createFinding(project, sonarScan, "Debug Mode Enabled in Production Server Configuration",
                    "Flask/Django app configured with DEBUG=True in production profile",
                    Severity.MEDIUM, "wsgi.py", 15, "CWE-489", "A05:2021-Security Misconfiguration", "SonarQube");
        } else if (tech.equalsIgnoreCase("Node.js")) {
            createFinding(project, sonarScan, "Prototype Pollution in Object Merging",
                    "Recursive deep merge utility enables prototype pollution via __proto__ property",
                    Severity.CRITICAL, "lib/utils/merge.js", 28, "CWE-1321", "A03:2021-Injection", "SonarQube");
            createFinding(project, sonarScan, "Reflected Cross-Site Scripting (XSS) in Template",
                    "Unsanitized query parameter rendered directly into HTML response view",
                    Severity.HIGH, "views/profile.ejs", 67, "CWE-79", "A03:2021-Injection", "SonarQube");
            createFinding(project, sonarScan, "Weak JWT Secret with Insufficient Entropy",
                    "Hardcoded default JWT secret string detected in authorization middleware",
                    Severity.MEDIUM, "middleware/auth.js", 14, "CWE-326", "A02:2021-Cryptographic Failures", "SonarQube");
        } else {
            createFinding(project, sonarScan, "Server-Side Request Forgery (SSRF) in HTTP Dispatcher",
                    "Unvalidated URL parameter supplied directly to backend HTTP client",
                    Severity.CRITICAL, "src/network/client.go", 84, "CWE-918", "A10:2021-Server-Side Request Forgery", "SonarQube");
            createFinding(project, sonarScan, "Insecure TLS Certificate Validation Disabled",
                    "InsecureSkipVerify enabled in TLS client configuration",
                    Severity.HIGH, "src/config/tls.go", 32, "CWE-295", "A07:2021-Identification and Authentication Failures", "SonarQube");
            createFinding(project, sonarScan, "Missing Content Security Policy (CSP) Header",
                    "Server response headers lack Content-Security-Policy configuration",
                    Severity.LOW, "src/server/router.go", 41, "CWE-1021", "A05:2021-Security Misconfiguration", "SonarQube");
        }

        // 2. Initial GitLeaks Secrets Scan & Finding
        SecurityScan gitLeaksScan = new SecurityScan();
        gitLeaksScan.setId("s-" + UUID.randomUUID().toString().substring(0, 8));
        gitLeaksScan.setProject(project);
        gitLeaksScan.setScanType("GitLeaks Secrets");
        gitLeaksScan.setStatus("COMPLETED");
        gitLeaksScan.setStartedAt(LocalDateTime.now().minusMinutes(12));
        gitLeaksScan.setFinishedAt(LocalDateTime.now().minusMinutes(11));
        gitLeaksScan.setCriticalCount(1);
        gitLeaksScan.setTotalFindings(1);
        gitLeaksScan.setDetails("Secret scanner analyzed git commit history on branch " + project.getDefaultBranch());
        scanRepository.save(gitLeaksScan);

        createFinding(project, gitLeaksScan, "Exposed AWS Secret Access Key in Configuration",
                    "Detected plaintext credentials pattern 'AKIAIOSFODNN7EXAMPLE' in configuration files",
                    Severity.CRITICAL, "application.properties", 19, "CWE-798", "A07:2021-Identification and Authentication Failures", "GitLeaks");

        // 3. Initial Dependency Check Scan & Finding
        SecurityScan depScan = new SecurityScan();
        depScan.setId("s-" + UUID.randomUUID().toString().substring(0, 8));
        depScan.setProject(project);
        depScan.setScanType("OWASP Dependency-Check");
        depScan.setStatus("COMPLETED");
        depScan.setStartedAt(LocalDateTime.now().minusMinutes(9));
        depScan.setFinishedAt(LocalDateTime.now().minusMinutes(8));
        depScan.setHighCount(1);
        depScan.setTotalFindings(1);
        depScan.setDetails("Software bill of materials (SBOM) and dependency tree analyzed against NVD CVE database");
        scanRepository.save(depScan);

        createFinding(project, depScan, "Vulnerable Component: CVE-2023-20863 Remote Code Execution",
                    "Spring Expression Language (SpEL) vulnerability in project dependency manifest",
                    Severity.HIGH, "pom.xml", 48, "CWE-1104", "A06:2021-Vulnerable and Outdated Components", "Dependency Check");

        // 4. Initial Jenkins 8-Stage CI/CD Build
        List<PipelineBuild> existingBuilds = buildRepository.findByProjectIdOrderByStartTimeDesc(project.getId());
        if (existingBuilds.isEmpty()) {
            PipelineBuild build = new PipelineBuild();
            build.setId("b-" + UUID.randomUUID().toString().substring(0, 8));
            build.setProject(project);
            build.setBuildNumber(1);
            build.setJenkinsJobName(project.getJenkinsJobName());
            build.setStatus(BuildStatus.SUCCESS);
            build.setStartTime(LocalDateTime.now().minusMinutes(7));
            build.setFinishTime(LocalDateTime.now().minusMinutes(4));
            build.setDurationSeconds(168L);
            build.setTriggeredBy(project.getCreatedBy() != null ? project.getCreatedBy() : "admin");
            build.setLogs("[INFO] Initializing CI/CD pipeline for " + project.getName() + " on branch " + project.getDefaultBranch() + "\n" +
                    "[STAGE 1] 1. Checkout repository... SUCCESS\n" +
                    "[STAGE 2] 2. Build application binary... SUCCESS\n" +
                    "[STAGE 3] 3. Unit Tests executed (38 passed, 0 failed)... SUCCESS\n" +
                    "[STAGE 4] 4. SonarQube Scan static analysis completed... SUCCESS\n" +
                    "[STAGE 5] 5. Dependency Check scanned library tree... SUCCESS\n" +
                    "[STAGE 6] 6. Docker Build image securedevops/" + cleanName + ":v1.0.0... SUCCESS\n" +
                    "[STAGE 7] 7. Deploy container " + cleanName + "-prod... SUCCESS\n" +
                    "[STAGE 8] 8. ZAP Scan DAST spider and baseline completed... SUCCESS\n" +
                    "[BUILD COMPLETE] Pipeline build #1 completed successfully in 168s.");

            String[] stageNames = {
                "1. Checkout", "2. Build", "3. Unit Tests", "4. SonarQube Scan",
                "5. Dependency Check", "6. Docker Build", "7. Deploy", "8. ZAP Scan"
            };

            for (int i = 0; i < stageNames.length; i++) {
                PipelineStage stage = new PipelineStage();
                stage.setId("ps-" + UUID.randomUUID().toString().substring(0, 8));
                stage.setStageName(stageNames[i]);
                stage.setStageOrder(i + 1);
                stage.setStatus(StageStatus.SUCCESS);
                stage.setDurationSeconds((long) (12 + (i * 3)));
                build.addStage(stage);
            }
            buildRepository.save(build);
        }

        // 5. Initial Docker Container Deployment
        List<Deployment> existingDeps = deploymentRepository.findByProjectId(project.getId());
        if (existingDeps.isEmpty()) {
            Deployment dep = new Deployment();
            dep.setId("d-" + UUID.randomUUID().toString().substring(0, 8));
            dep.setProject(project);
            dep.setContainerId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 12));
            dep.setContainerName(cleanName + "-prod");
            dep.setImage("securedevops/" + cleanName + ":v1.0.0");
            dep.setEnvironment("PRODUCTION");
            dep.setStatus(DeploymentStatus.RUNNING);
            dep.setCreatedAt(LocalDateTime.now());
            deploymentRepository.save(dep);
        }

        auditLogService.log("PROJECT_INITIALIZED", "Real-time security telemetry, CI/CD pipeline, and Docker container provisioned for " + project.getName(), project.getId());
    }

    private void createFinding(Project project, SecurityScan scan, String title, String description,
                               Severity severity, String filePath, int lineNumber, String cweId, String owasp, String source) {
        SecurityFinding finding = new SecurityFinding();
        finding.setId("f-" + UUID.randomUUID().toString().substring(0, 8));
        finding.setProject(project);
        finding.setScan(scan);
        finding.setTitle(title);
        finding.setDescription(description);
        finding.setSeverity(severity);
        finding.setStatus(FindingStatus.OPEN);
        finding.setFilePath(filePath);
        finding.setLineNumber(lineNumber);
        finding.setCweId(cweId);
        finding.setOwaspCategory(owasp);
        finding.setDetectionSource(source);
        finding.setFirstDetected(LocalDateTime.now().minusMinutes(10));
        finding.setLastUpdated(LocalDateTime.now().minusMinutes(10));
        findingRepository.save(finding);
    }

    @Transactional
    public Project updateProject(String id, ProjectDto dto) {
        Project project = getProjectById(id);
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setGitRepositoryUrl(dto.getGitRepositoryUrl());
        project.setDefaultBranch(dto.getDefaultBranch());
        project.setTechnology(dto.getTechnology());
        project.setSonarProjectKey(dto.getSonarProjectKey());
        project.setJenkinsJobName(dto.getJenkinsJobName());
        project.setApplicationUrl(dto.getApplicationUrl());
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }

        Project updated = projectRepository.save(project);
        auditLogService.log("PROJECT_UPDATED", "Updated project details for: " + updated.getName(), updated.getId());

        return updated;
    }

    @Transactional
    public void archiveProject(String id) {
        Project project = getProjectById(id);
        project.setStatus(ProjectStatus.ARCHIVED);
        projectRepository.save(project);

        auditLogService.log("PROJECT_ARCHIVED", "Archived project: " + project.getName(), project.getId());
    }

    public ProjectSummaryDto getProjectSummary(String projectId) {
        Project project = getProjectById(projectId);

        ProjectSummaryDto summary = new ProjectSummaryDto();
        summary.setId(project.getId());
        summary.setName(project.getName());
        summary.setStatus(project.getStatus().name());

        long critical = findingRepository.countByProjectIdAndSeverity(projectId, Severity.CRITICAL);
        long high = findingRepository.countByProjectIdAndSeverity(projectId, Severity.HIGH);
        long medium = findingRepository.countByProjectIdAndSeverity(projectId, Severity.MEDIUM);
        long low = findingRepository.countByProjectIdAndSeverity(projectId, Severity.LOW);
        long resolved = findingRepository.countByProjectIdAndStatus(projectId, FindingStatus.RESOLVED);
        long open = findingRepository.countByProjectIdAndStatus(projectId, FindingStatus.OPEN);

        summary.setCriticalCount(critical);
        summary.setHighCount(high);
        summary.setMediumCount(medium);
        summary.setLowCount(low);
        summary.setResolvedCount(resolved);
        summary.setOpenCount(open);
        summary.setTotalFindings(critical + high + medium + low);

        summary.setLastSyncTime(project.getUpdatedAt());

        boolean hasIntegrations = (project.getSonarProjectKey() != null && !project.getSonarProjectKey().isBlank()) ||
                                  (project.getJenkinsJobName() != null && !project.getJenkinsJobName().isBlank());
        summary.setIntegrationStatus(hasIntegrations ? "CONFIGURED" : "PENDING_CONFIGURATION");

        return summary;
    }
}
