package com.securedevops.controller;

import com.securedevops.entity.PipelineBuild;
import com.securedevops.service.PipelineService;
import com.securedevops.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/pipelines")
public class PipelineController {

    private final PipelineService pipelineService;
    private final ProjectService projectService;

    public PipelineController(PipelineService pipelineService, ProjectService projectService) {
        this.pipelineService = pipelineService;
        this.projectService = projectService;
    }

    @GetMapping
    public String listPipelines(Model model) {
        model.addAttribute("builds", pipelineService.getRecentBuilds(20));
        model.addAttribute("projects", projectService.getActiveProjects());
        return "pipelines/list";
    }

    @GetMapping("/{id}")
    public String viewPipelineDetail(@PathVariable String id, Model model) {
        PipelineBuild build = pipelineService.getBuildById(id);
        model.addAttribute("build", build);
        return "pipelines/detail";
    }

    @PostMapping("/trigger/{projectId}")
    public String triggerPipeline(@PathVariable String projectId, Principal principal, RedirectAttributes redirectAttributes) {
        String username = principal != null ? principal.getName() : "admin";
        PipelineBuild build = pipelineService.triggerBuild(projectId, username);
        redirectAttributes.addFlashAttribute("successMessage", "Triggered new pipeline build #" + build.getBuildNumber() + " successfully!");
        return "redirect:/pipelines";
    }
}
