package com.securedevops.controller;

import com.securedevops.dto.DashboardSummaryDto;
import com.securedevops.dto.IntegrationStatusDto;
import com.securedevops.dto.ProjectComplianceDto;
import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.integration.*;
import com.securedevops.security.SecurityUtils;
import com.securedevops.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final SonarQubeIntegrationService sonarQubeService;
    private final JenkinsIntegrationService jenkinsService;
    private final ZapIntegrationService zapService;
    private final DockerIntegrationService dockerService;
    private final GitLeaksIntegrationService gitLeaksService;
    private final DependencyCheckIntegrationService dependencyCheckService;

    public DashboardController(DashboardService dashboardService,
                               SonarQubeIntegrationService sonarQubeService,
                               JenkinsIntegrationService jenkinsService,
                               ZapIntegrationService zapService,
                               DockerIntegrationService dockerService,
                               GitLeaksIntegrationService gitLeaksService,
                               DependencyCheckIntegrationService dependencyCheckService) {
        this.dashboardService = dashboardService;
        this.sonarQubeService = sonarQubeService;
        this.jenkinsService = jenkinsService;
        this.zapService = zapService;
        this.dockerService = dockerService;
        this.gitLeaksService = gitLeaksService;
        this.dependencyCheckService = dependencyCheckService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        if (SecurityUtils.isAdmin()) {
            return "redirect:/admin/dashboard";
        }
        if (SecurityUtils.isAuditor()) {
            return "redirect:/auditor/dashboard";
        }

        populateCommonDashboardModel(model);
        return "dashboard/index";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        populateCommonDashboardModel(model);

        List<User> users = dashboardService.getAllRegisteredUsers();
        long adminCount = users.stream().filter(u -> u.getRole() == Role.ROLE_ADMIN).count();
        long developerCount = users.stream().filter(u -> u.getRole() == Role.ROLE_DEVELOPER).count();
        long auditorCount = users.stream().filter(u -> u.getRole() == Role.ROLE_AUDITOR).count();

        List<IntegrationStatusDto> integrations = List.of(
                sonarQubeService.getStatus(),
                jenkinsService.getStatus(),
                zapService.getStatus(),
                dockerService.getStatus(),
                gitLeaksService.getStatus(),
                dependencyCheckService.getStatus()
        );

        long activeIntegrationsCount = integrations.stream()
                .filter(i -> "CONNECTED".equals(i.getStatus()) || "MOCK_MODE_ACTIVE".equals(i.getStatus()))
                .count();

        model.addAttribute("users", users);
        model.addAttribute("totalUsersCount", users.size());
        model.addAttribute("adminCount", adminCount);
        model.addAttribute("developerCount", developerCount);
        model.addAttribute("auditorCount", auditorCount);
        model.addAttribute("integrations", integrations);
        model.addAttribute("activeIntegrationsCount", activeIntegrationsCount);
        model.addAttribute("totalAuditEvents", dashboardService.getTotalAuditEventsCount());

        return "dashboard/admin";
    }

    @GetMapping("/auditor/dashboard")
    public String auditorDashboard(Model model) {
        DashboardSummaryDto summary = populateCommonDashboardModel(model);

        long openRisksCount = summary.getCriticalCount() + summary.getHighCount();
        long totalFindingsAndResolved = summary.getTotalVulnerabilities();
        long remediationRate = totalFindingsAndResolved > 0
                ? Math.round((summary.getResolvedCount() * 100.0) / totalFindingsAndResolved)
                : 0L;

        List<ProjectComplianceDto> complianceMatrix = dashboardService.getProjectComplianceMatrix();
        long compliantProjectsCount = complianceMatrix.stream()
                .filter(m -> "COMPLIANT".equals(m.getComplianceStatus()))
                .count();

        model.addAttribute("openRisksCount", openRisksCount);
        model.addAttribute("remediationRate", remediationRate);
        model.addAttribute("totalAuditEvents", dashboardService.getTotalAuditEventsCount());
        model.addAttribute("complianceMatrix", complianceMatrix);
        model.addAttribute("compliantProjectsCount", compliantProjectsCount);

        return "dashboard/auditor";
    }

    private DashboardSummaryDto populateCommonDashboardModel(Model model) {
        DashboardSummaryDto summary = dashboardService.getDashboardSummary();
        model.addAttribute("summary", summary);
        model.addAttribute("projects", dashboardService.getProjectsOverview());
        model.addAttribute("recentScans", dashboardService.getRecentScans(5));
        model.addAttribute("recentBuilds", dashboardService.getRecentBuilds(5));
        model.addAttribute("auditLogs", dashboardService.getRecentAuditLogs(8));
        model.addAttribute("currentUsername", SecurityUtils.getCurrentUsername().orElse("User"));
        return summary;
    }
}
