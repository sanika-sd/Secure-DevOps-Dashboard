package com.securedevops.controller;

import com.securedevops.dto.ConnectionTestResultDto;
import com.securedevops.integration.*;
import com.securedevops.service.SystemSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsApiController {

    private final SonarQubeIntegrationService sonarQubeService;
    private final JenkinsIntegrationService jenkinsService;
    private final ZapIntegrationService zapService;
    private final DockerIntegrationService dockerService;
    private final GitLeaksIntegrationService gitLeaksService;
    private final DependencyCheckIntegrationService dependencyCheckService;
    private final SystemSettingService settingService;

    public SettingsApiController(SonarQubeIntegrationService sonarQubeService,
                                 JenkinsIntegrationService jenkinsService,
                                 ZapIntegrationService zapService,
                                 DockerIntegrationService dockerService,
                                 GitLeaksIntegrationService gitLeaksService,
                                 DependencyCheckIntegrationService dependencyCheckService,
                                 SystemSettingService settingService) {
        this.sonarQubeService = sonarQubeService;
        this.jenkinsService = jenkinsService;
        this.zapService = zapService;
        this.dockerService = dockerService;
        this.gitLeaksService = gitLeaksService;
        this.dependencyCheckService = dependencyCheckService;
        this.settingService = settingService;
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> getAllSettings() {
        return ResponseEntity.ok(settingService.getAllSettings());
    }

    @PostMapping("/test/{tool}")
    public ResponseEntity<ConnectionTestResultDto> testToolConnection(@PathVariable String tool,
                                                                      @RequestBody(required = false) Map<String, String> payload) {
        String url = (payload != null) ? payload.get("url") : null;
        String token = (payload != null) ? payload.get("token") : null;
        String username = (payload != null) ? payload.get("username") : null;

        ConnectionTestResultDto result = switch (tool.toLowerCase()) {
            case "sonarqube" -> sonarQubeService.testConnection(url, token);
            case "jenkins" -> jenkinsService.testConnection(url, username, token);
            case "zap" -> zapService.testConnection(url, token);
            case "docker" -> dockerService.testConnection(url);
            case "gitleaks" -> gitLeaksService.testConnection(url);
            case "dependency-check" -> dependencyCheckService.testConnection(url);
            default -> new ConnectionTestResultDto(tool, false, "UNKNOWN", "Unsupported tool: " + tool, url, 0);
        };

        return ResponseEntity.ok(result);
    }
}
