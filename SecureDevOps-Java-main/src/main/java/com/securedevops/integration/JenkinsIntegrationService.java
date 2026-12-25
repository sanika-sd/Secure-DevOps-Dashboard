package com.securedevops.integration;

import com.securedevops.dto.ConnectionTestResultDto;
import com.securedevops.dto.IntegrationStatusDto;
import com.securedevops.service.PipelineService;
import com.securedevops.service.SystemSettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class JenkinsIntegrationService {

    @Value("${integration.jenkins.url:http://localhost:8080/jenkins}")
    private String defaultJenkinsUrl;

    @Value("${integration.jenkins.username:admin}")
    private String defaultUsername;

    @Value("${integration.jenkins.token:demo_token}")
    private String defaultToken;

    private final PipelineService pipelineService;
    private final SystemSettingService settingService;
    private final WebClient webClient;

    public JenkinsIntegrationService(PipelineService pipelineService,
                                     SystemSettingService settingService) {
        this.pipelineService = pipelineService;
        this.settingService = settingService;
        this.webClient = WebClient.builder().build();
    }

    public String getJenkinsUrl() {
        return settingService.getSetting("jenkins.url", defaultJenkinsUrl);
    }

    public String getUsername() {
        return settingService.getSetting("jenkins.username", defaultUsername);
    }

    public String getToken() {
        return settingService.getSetting("jenkins.token", defaultToken);
    }

    public String getOperationMode() {
        return settingService.getSetting("jenkins.mode", "AUTO");
    }

    public IntegrationStatusDto getStatus() {
        String url = getJenkinsUrl();
        String mode = getOperationMode();

        if ("MOCK".equalsIgnoreCase(mode)) {
            return new IntegrationStatusDto("Jenkins CI/CD", "DEMO_MODE_ACTIVE", url,
                    "Enforced Local Simulation Mode: Jenkins 8-stage pipeline simulator ready.", true);
        }

        boolean available = checkConnection(url);
        if (available) {
            return new IntegrationStatusDto("Jenkins CI/CD", "CONNECTED", url,
                    "Jenkins master controller responding at " + url, true);
        } else {
            String status = "LIVE".equalsIgnoreCase(mode) ? "DISCONNECTED" : "DEMO_MODE_ACTIVE";
            String details = "LIVE".equalsIgnoreCase(mode) ?
                    "Jenkins server unreachable at " + url + " (LIVE mode enforced)." :
                    "Jenkins server unreachable at " + url + "; pipeline demonstration simulator active.";
            return new IntegrationStatusDto("Jenkins CI/CD", status, url, details, true);
        }
    }

    public ConnectionTestResultDto testConnection(String urlOverride, String userOverride, String tokenOverride) {
        String url = (urlOverride != null && !urlOverride.isBlank()) ? urlOverride : getJenkinsUrl();
        String mode = getOperationMode();
        long start = System.currentTimeMillis();

        if ("MOCK".equalsIgnoreCase(mode)) {
            return new ConnectionTestResultDto("Jenkins CI/CD", true, "MOCK_FALLBACK",
                    "Jenkins simulation engine is active and ready (MOCK mode active).", url, 5);
        }

        try {
            String response = webClient.get()
                    .uri(url + "/api/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(java.time.Duration.ofSeconds(3));
            long latency = System.currentTimeMillis() - start;

            if (response != null) {
                return new ConnectionTestResultDto("Jenkins CI/CD", true, "CONNECTED",
                        "Successfully contacted Jenkins master API! Pipelines ready to trigger.", url, latency);
            }
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            if (!"LIVE".equalsIgnoreCase(mode)) {
                return new ConnectionTestResultDto("Jenkins CI/CD", true, "MOCK_FALLBACK",
                        "Jenkins master offline (" + e.getMessage() + "). Pipeline simulation fallback ready.", url, latency);
            } else {
                return new ConnectionTestResultDto("Jenkins CI/CD", false, "FAILED",
                        "Connection failed: " + e.getMessage(), url, latency);
            }
        }

        return new ConnectionTestResultDto("Jenkins CI/CD", true, "MOCK_FALLBACK",
                "Pipeline simulation engine is active.", url, 10);
    }

    private boolean checkConnection(String url) {
        try {
            String response = webClient.get()
                    .uri(url + "/api/json")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block(java.time.Duration.ofSeconds(2));
            return response != null;
        } catch (Exception e) {
            return false;
        }
    }
}
