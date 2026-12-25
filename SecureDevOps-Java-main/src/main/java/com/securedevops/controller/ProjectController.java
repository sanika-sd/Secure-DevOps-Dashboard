package com.securedevops.controller;

import com.securedevops.dto.ProjectDto;
import com.securedevops.dto.ProjectSummaryDto;
import com.securedevops.entity.Project;
import com.securedevops.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final SecurityFindingService findingService;
    private final PipelineService pipelineService;
    private final DeploymentService deploymentService;
    private final AuditLogService auditLogService;

    public ProjectController(ProjectService projectService,
                             SecurityFindingService findingService,
                             PipelineService pipelineService,
                             DeploymentService deploymentService,
                             AuditLogService auditLogService) {
        this.projectService = projectService;
        this.findingService = findingService;
        this.pipelineService = pipelineService;
        this.deploymentService = deploymentService;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String listProjects(Model model) {
        model.addAttribute("projects", projectService.getAllProjects());
        return "projects/list";
    }

    @GetMapping("/new")
    public String createProjectForm(Model model) {
        model.addAttribute("projectDto", new ProjectDto());
        return "projects/form";
    }

    @PostMapping
    public String saveProject(@Valid @ModelAttribute("projectDto") ProjectDto projectDto,
                              BindingResult bindingResult,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return "projects/form";
        }

        Project project = projectService.createProject(projectDto);
        redirectAttributes.addFlashAttribute("successMessage", "Project '" + project.getName() + "' created successfully!");

        return "redirect:/projects/" + project.getId();
    }

    @GetMapping("/{id}")
    public String viewProjectDetail(@PathVariable String id, Model model) {
        Project project = projectService.getProjectById(id);
        projectService.ensureProjectTelemetry(project);
        ProjectSummaryDto summary = projectService.getProjectSummary(id);

        model.addAttribute("project", project);
        model.addAttribute("summary", summary);
        model.addAttribute("findings", findingService.getFindingsByProject(id));
        model.addAttribute("builds", pipelineService.getBuildsByProject(id));
        model.addAttribute("deployments", deploymentService.getDeploymentsByProject(id));
        model.addAttribute("scans", projectService.getScansByProject(id));
        model.addAttribute("auditLogs", auditLogService.getLogsByProject(id));

        return "projects/detail";
    }

    @GetMapping("/{id}/edit")
    public String editProjectForm(@PathVariable String id, Model model) {
        Project project = projectService.getProjectById(id);
        ProjectDto dto = new ProjectDto();
        dto.setId(project.getId());
        dto.setName(project.getName());
        dto.setDescription(project.getDescription());
        dto.setGitRepositoryUrl(project.getGitRepositoryUrl());
        dto.setDefaultBranch(project.getDefaultBranch());
        dto.setTechnology(project.getTechnology());
        dto.setSonarProjectKey(project.getSonarProjectKey());
        dto.setJenkinsJobName(project.getJenkinsJobName());
        dto.setApplicationUrl(project.getApplicationUrl());
        dto.setStatus(project.getStatus());

        model.addAttribute("projectDto", dto);
        model.addAttribute("isEdit", true);
        return "projects/form";
    }

    @PostMapping("/{id}/edit")
    public String updateProject(@PathVariable String id,
                                @Valid @ModelAttribute("projectDto") ProjectDto projectDto,
                                BindingResult bindingResult,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "projects/form";
        }

        Project updated = projectService.updateProject(id, projectDto);
        redirectAttributes.addFlashAttribute("successMessage", "Project '" + updated.getName() + "' updated successfully!");

        return "redirect:/projects/" + updated.getId();
    }

    @PostMapping("/{id}/archive")
    public String archiveProject(@PathVariable String id, RedirectAttributes redirectAttributes) {
        projectService.archiveProject(id);
        redirectAttributes.addFlashAttribute("successMessage", "Project archived successfully.");
        return "redirect:/projects";
    }
}
