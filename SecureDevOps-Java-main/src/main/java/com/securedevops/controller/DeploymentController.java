package com.securedevops.controller;

import com.securedevops.service.DeploymentService;
import com.securedevops.service.ProjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/deployments")
public class DeploymentController {

    private final DeploymentService deploymentService;
    private final ProjectService projectService;

    public DeploymentController(DeploymentService deploymentService, ProjectService projectService) {
        this.deploymentService = deploymentService;
        this.projectService = projectService;
    }

    @GetMapping
    public String listDeployments(Model model) {
        model.addAttribute("deployments", deploymentService.getAllDeployments());
        model.addAttribute("projects", projectService.getActiveProjects());
        return "deployments/list";
    }

    @PostMapping("/{id}/start")
    public String startContainer(@PathVariable String id,
                                 @RequestParam(required = false) String returnUrl,
                                 RedirectAttributes redirectAttributes) {
        deploymentService.startContainer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Container start command issued successfully.");
        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/deployments";
    }

    @PostMapping("/{id}/stop")
    public String stopContainer(@PathVariable String id,
                                @RequestParam(required = false) String returnUrl,
                                RedirectAttributes redirectAttributes) {
        deploymentService.stopContainer(id);
        redirectAttributes.addFlashAttribute("successMessage", "Container stop command issued successfully.");
        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/deployments";
    }
}
