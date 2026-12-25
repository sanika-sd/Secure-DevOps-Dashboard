package com.securedevops.controller;

import com.securedevops.dto.DashboardSummaryDto;
import com.securedevops.dto.ProjectSummaryDto;
import com.securedevops.entity.*;
import com.securedevops.integration.*;
import com.securedevops.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProjectApiController {

    private final ProjectService projectService;
    private final SecurityFindingService findingService;
    private final PipelineService pipelineService;
    private final DeploymentService deploymentService;
    private final DashboardService dashboardService;
    private final SonarQubeIntegrationService sonarQubeService;
    private final ZapIntegrationService zapService;
    private final GitLeaksIntegrationService gitLeaksService;
    private final DependencyCheckIntegrationService dependencyCheckService;

    public ProjectApiController(ProjectService projectService,
                                SecurityFindingService findingService,
                                PipelineService pipelineService,
                                DeploymentService deploymentService,
                                DashboardService dashboardService,
                                SonarQubeIntegrationService sonarQubeService,
                                ZapIntegrationService zapService,
                                GitLeaksIntegrationService gitLeaksService,
                                DependencyCheckIntegrationService dependencyCheckService) {
        this.projectService = projectService;
        this.findingService = findingService;
        this.pipelineService = pipelineService;
        this.deploymentService = deploymentService;
        this.dashboardService = dashboardService;
        this.sonarQubeService = sonarQubeService;
        this.zapService = zapService;
        this.gitLeaksService = gitLeaksService;
        this.dependencyCheckService = dependencyCheckService;
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryDto> getDashboardSummary() {
        return ResponseEntity.ok(dashboardService.getDashboardSummary());
    }

    @GetMapping("/projects/{id}/summary")
    public ResponseEntity<ProjectSummaryDto> getProjectSummary(@PathVariable String id) {
        return ResponseEntity.ok(projectService.getProjectSummary(id));
    }

    @GetMapping("/projects/{id}/findings")
    public ResponseEntity<List<SecurityFinding>> getProjectFindings(@PathVariable String id) {
        return ResponseEntity.ok(findingService.getFindingsByProject(id));
    }

    @GetMapping("/projects/{id}/builds")
    public ResponseEntity<List<PipelineBuild>> getProjectBuilds(@PathVariable String id) {
        return ResponseEntity.ok(pipelineService.getBuildsByProject(id));
    }

    @GetMapping("/projects/{id}/deployments")
    public ResponseEntity<List<Deployment>> getProjectDeployments(@PathVariable String id) {
        return ResponseEntity.ok(deploymentService.getDeploymentsByProject(id));
    }

    // Explicit manual scan/sync actions
    @PostMapping({"/projects/{id}/sync/sonarqube", "/projects/{id}/scan/sonarqube"})
    public ResponseEntity<SecurityScan> syncSonarQube(@PathVariable String id) {
        return ResponseEntity.ok(sonarQubeService.syncSonarQubeFindings(id));
    }

    @PostMapping({"/projects/{id}/sync/zap", "/projects/{id}/scan/zap"})
    public ResponseEntity<SecurityScan> runZapScan(@PathVariable String id) {
        return ResponseEntity.ok(zapService.runZapScan(id));
    }

    @PostMapping({"/projects/{id}/sync/gitleaks", "/projects/{id}/scan/gitleaks"})
    public ResponseEntity<SecurityScan> runGitLeaksScan(@PathVariable String id) {
        return ResponseEntity.ok(gitLeaksService.runGitLeaksScan(id));
    }

    @PostMapping({"/projects/{id}/sync/dependency-check", "/projects/{id}/scan/dependency-check"})
    public ResponseEntity<SecurityScan> runDependencyCheck(@PathVariable String id) {
        return ResponseEntity.ok(dependencyCheckService.runDependencyCheck(id));
    }
}
