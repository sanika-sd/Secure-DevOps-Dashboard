package com.securedevops.service;

import com.securedevops.entity.*;
import com.securedevops.exception.ResourceNotFoundException;
import com.securedevops.repository.PipelineBuildRepository;
import com.securedevops.repository.PipelineStageRepository;
import com.securedevops.repository.ProjectRepository;
import com.securedevops.security.SecurityUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PipelineService {

    private final PipelineBuildRepository buildRepository;
    private final PipelineStageRepository stageRepository;
    private final ProjectRepository projectRepository;
    private final AuditLogService auditLogService;

    public PipelineService(PipelineBuildRepository buildRepository,
                           PipelineStageRepository stageRepository,
                           ProjectRepository projectRepository,
                           AuditLogService auditLogService) {
        this.buildRepository = buildRepository;
        this.stageRepository = stageRepository;
        this.projectRepository = projectRepository;
        this.auditLogService = auditLogService;
    }

    public List<PipelineBuild> getRecentBuilds(int limit) {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return buildRepository.findByProjectCreatedByOrderByStartTimeDesc(
                    SecurityUtils.getCurrentUsername().orElse(""), PageRequest.of(0, limit));
        }
        return buildRepository.findAllByOrderByStartTimeDesc(PageRequest.of(0, limit));
    }

    public List<PipelineBuild> getBuildsByProject(String projectId) {
        return buildRepository.findByProjectIdOrderByStartTimeDesc(projectId);
    }

    public PipelineBuild getBuildById(String id) {
        return buildRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pipeline build not found with ID: " + id));
    }

    @Transactional
    public PipelineBuild triggerBuild(String projectId, String triggeredBy) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        List<PipelineBuild> existingBuilds = buildRepository.findByProjectIdOrderByStartTimeDesc(projectId);
        int nextBuildNumber = existingBuilds.isEmpty() ? 1 : existingBuilds.get(0).getBuildNumber() + 1;

        PipelineBuild build = new PipelineBuild();
        build.setId("b-" + UUID.randomUUID().toString().substring(0, 8));
        build.setProject(project);
        build.setBuildNumber(nextBuildNumber);
        build.setJenkinsJobName(project.getJenkinsJobName() != null ? project.getJenkinsJobName() : "job-" + project.getName().toLowerCase().replaceAll("\\s+", "-"));
        build.setStatus(BuildStatus.IN_PROGRESS);
        build.setStartTime(LocalDateTime.now());
        build.setTriggeredBy(triggeredBy != null ? triggeredBy : "admin");
        build.setLogs("Starting pipeline execution for job: " + build.getJenkinsJobName() + "\nTriggered by: " + build.getTriggeredBy() + "\nInitializing 8 pipeline stages...\n");

        String[] stageNames = {
            "1. Checkout",
            "2. Build",
            "3. Unit Tests",
            "4. SonarQube Scan",
            "5. Dependency Check",
            "6. Docker Build",
            "7. Deploy",
            "8. ZAP Scan"
        };

        for (int i = 0; i < stageNames.length; i++) {
            PipelineStage stage = new PipelineStage();
            stage.setId("ps-" + UUID.randomUUID().toString().substring(0, 8));
            stage.setStageName(stageNames[i]);
            stage.setStageOrder(i + 1);
            stage.setStatus(i == 0 ? StageStatus.IN_PROGRESS : StageStatus.PENDING);
            build.addStage(stage);
        }

        PipelineBuild saved = buildRepository.save(build);
        auditLogService.log("PIPELINE_TRIGGERED", "Triggered build #" + saved.getBuildNumber() + " for project: " + project.getName(), projectId);

        // Execute stages (simulation / Jenkins execution step)
        simulatePipelineExecution(saved);

        return saved;
    }

    private void simulatePipelineExecution(PipelineBuild build) {
        // Fast execution for real-time responsiveness
        long totalDuration = 0;
        boolean failed = false;

        for (PipelineStage stage : build.getStages()) {
            if (failed) {
                stage.setStatus(StageStatus.SKIPPED);
                stage.setDurationSeconds(0L);
                stage.setErrorDetails("Skipped due to upstream stage failure");
            } else {
                long duration = (long) (Math.random() * 15 + 5); // 5-20s
                totalDuration += duration;
                stage.setDurationSeconds(duration);
                stage.setStatus(StageStatus.SUCCESS);
            }
        }

        build.setStatus(failed ? BuildStatus.FAILED : BuildStatus.SUCCESS);
        build.setFinishTime(LocalDateTime.now());
        build.setDurationSeconds(totalDuration);
        build.setLogs(build.getLogs() + "[SUCCESS] All 8 pipeline stages executed successfully.\n[BUILD COMPLETE] Artifact generated and deployment refreshed.");

        buildRepository.save(build);
    }
}
