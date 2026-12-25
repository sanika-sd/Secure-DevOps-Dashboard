package com.securedevops.controller;

import com.securedevops.dto.IntegrationStatusDto;
import com.securedevops.integration.*;
import com.securedevops.service.AuditLogService;
import com.securedevops.service.SystemSettingService;
import com.securedevops.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/settings")
public class SettingsController {

    private final SonarQubeIntegrationService sonarQubeService;
    private final JenkinsIntegrationService jenkinsService;
    private final ZapIntegrationService zapService;
    private final GitLeaksIntegrationService gitLeaksService;
    private final DependencyCheckIntegrationService dependencyCheckService;
    private final DockerIntegrationService dockerService;
    private final SystemSettingService settingService;
    private final UserService userService;
    private final AuditLogService auditLogService;

    public SettingsController(SonarQubeIntegrationService sonarQubeService,
                              JenkinsIntegrationService jenkinsService,
                              ZapIntegrationService zapService,
                              GitLeaksIntegrationService gitLeaksService,
                              DependencyCheckIntegrationService dependencyCheckService,
                              DockerIntegrationService dockerService,
                              SystemSettingService settingService,
                              UserService userService,
                              AuditLogService auditLogService) {
        this.sonarQubeService = sonarQubeService;
        this.jenkinsService = jenkinsService;
        this.zapService = zapService;
        this.gitLeaksService = gitLeaksService;
        this.dependencyCheckService = dependencyCheckService;
        this.dockerService = dockerService;
        this.settingService = settingService;
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String settingsPage(Model model) {
        List<IntegrationStatusDto> integrations = new ArrayList<>();
        integrations.add(sonarQubeService.getStatus());
        integrations.add(jenkinsService.getStatus());
        integrations.add(zapService.getStatus());
        integrations.add(dockerService.getStatus());
        integrations.add(gitLeaksService.getStatus());
        integrations.add(dependencyCheckService.getStatus());

        model.addAttribute("integrations", integrations);
        model.addAttribute("settings", settingService.getAllSettings());
        model.addAttribute("users", userService.getAllUsers());

        return "settings/index";
    }

    @PostMapping("/save")
    public String saveSettings(@RequestParam Map<String, String> allParams,
                               RedirectAttributes redirectAttributes) {
        // Filter out CSRF token from being saved as setting
        allParams.remove("_csrf");

        settingService.updateAll(allParams);
        auditLogService.log("SETTINGS_UPDATED", "Updated DevSecOps tool endpoints, authentication tokens, and system preferences", null);

        redirectAttributes.addFlashAttribute("successMessage", "Integration and system settings updated successfully!");
        return "redirect:/settings";
    }
}
