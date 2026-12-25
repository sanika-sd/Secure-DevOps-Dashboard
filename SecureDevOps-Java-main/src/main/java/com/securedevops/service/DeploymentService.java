package com.securedevops.service;

import com.securedevops.entity.Deployment;
import com.securedevops.entity.DeploymentStatus;
import com.securedevops.entity.Project;
import com.securedevops.exception.ResourceNotFoundException;
import com.securedevops.repository.DeploymentRepository;
import com.securedevops.repository.ProjectRepository;
import com.securedevops.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DeploymentService {

    private final DeploymentRepository deploymentRepository;
    private final ProjectRepository projectRepository;
    private final AuditLogService auditLogService;

    public DeploymentService(DeploymentRepository deploymentRepository,
                             ProjectRepository projectRepository,
                             AuditLogService auditLogService) {
        this.deploymentRepository = deploymentRepository;
        this.projectRepository = projectRepository;
        this.auditLogService = auditLogService;
    }

    public List<Deployment> getAllDeployments() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return deploymentRepository.findByProjectCreatedBy(SecurityUtils.getCurrentUsername().orElse(""));
        }
        return deploymentRepository.findAll();
    }

    public List<Deployment> getDeploymentsByProject(String projectId) {
        return deploymentRepository.findByProjectId(projectId);
    }

    public long getRunningContainersCount() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return deploymentRepository.countByProjectCreatedByAndStatus(
                    SecurityUtils.getCurrentUsername().orElse(""), DeploymentStatus.RUNNING);
        }
        return deploymentRepository.countByStatus(DeploymentStatus.RUNNING);
    }

    public Deployment getDeploymentById(String id) {
        return deploymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deployment not found with ID: " + id));
    }

    @Transactional
    public Deployment startContainer(String id) {
        Deployment deployment = getDeploymentById(id);
        deployment.setStatus(DeploymentStatus.RUNNING);
        Deployment saved = deploymentRepository.save(deployment);

        auditLogService.log("DOCKER_CONTAINER_STARTED", 
                "Started Docker container: " + saved.getContainerName() + " (" + saved.getContainerId() + ")", 
                saved.getProject() != null ? saved.getProject().getId() : null);

        return saved;
    }

    @Transactional
    public Deployment stopContainer(String id) {
        Deployment deployment = getDeploymentById(id);
        deployment.setStatus(DeploymentStatus.STOPPED);
        Deployment saved = deploymentRepository.save(deployment);

        auditLogService.log("DOCKER_CONTAINER_STOPPED", 
                "Stopped Docker container: " + saved.getContainerName() + " (" + saved.getContainerId() + ")", 
                saved.getProject() != null ? saved.getProject().getId() : null);

        return saved;
    }

    @Transactional
    public Deployment createDeployment(String projectId, String containerName, String image, String env) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with ID: " + projectId));

        Deployment deployment = new Deployment();
        deployment.setId("d-" + UUID.randomUUID().toString().substring(0, 8));
        deployment.setProject(project);
        deployment.setContainerId(UUID.randomUUID().toString().replaceAll("-", "").substring(0, 12));
        deployment.setContainerName(containerName);
        deployment.setImage(image);
        deployment.setEnvironment(env != null ? env : "PRODUCTION");
        deployment.setStatus(DeploymentStatus.RUNNING);
        deployment.setCreatedAt(LocalDateTime.now());

        Deployment saved = deploymentRepository.save(deployment);
        auditLogService.log("DEPLOYMENT_CREATED", "Deployed container " + containerName + " for project " + project.getName(), projectId);

        return saved;
    }
}
