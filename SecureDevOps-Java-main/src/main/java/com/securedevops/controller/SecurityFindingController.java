package com.securedevops.controller;

import com.securedevops.dto.ResolveFindingDto;
import com.securedevops.entity.FindingStatus;
import com.securedevops.entity.Severity;
import com.securedevops.service.ProjectService;
import com.securedevops.service.SecurityFindingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/findings")
public class SecurityFindingController {

    private final SecurityFindingService findingService;
    private final ProjectService projectService;

    public SecurityFindingController(SecurityFindingService findingService, ProjectService projectService) {
        this.findingService = findingService;
        this.projectService = projectService;
    }

    @GetMapping
    public String listFindings(@RequestParam(required = false) String projectId,
                               @RequestParam(required = false) Severity severity,
                               @RequestParam(required = false) FindingStatus status,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size,
                               Model model) {
        model.addAttribute("findingsPage", findingService.getFilteredFindings(projectId, severity, status, page, size));
        model.addAttribute("projects", projectService.getAllProjects());
        model.addAttribute("selectedProject", projectId);
        model.addAttribute("selectedSeverity", severity);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("resolveFindingDto", new ResolveFindingDto());
        return "findings/list";
    }

    @PostMapping("/{id}/resolve")
    public String resolveFinding(@PathVariable String id,
                                 @Valid @ModelAttribute("resolveFindingDto") ResolveFindingDto dto,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        dto.setFindingId(id);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resolution notes are required.");
            return "redirect:/findings";
        }

        findingService.resolveFinding(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Finding resolved successfully and recorded in audit log.");
        return "redirect:/findings";
    }
}
