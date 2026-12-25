package com.securedevops.controller;

import com.securedevops.dto.ProjectComplianceDto;
import com.securedevops.service.DashboardService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/auditor")
public class AuditorController {

    private final DashboardService dashboardService;

    public AuditorController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/compliance")
    public String complianceMatrix(Model model) {
        List<ProjectComplianceDto> matrix = dashboardService.getProjectComplianceMatrix();
        long compliantCount = matrix.stream().filter(m -> "COMPLIANT".equals(m.getComplianceStatus())).count();
        long atRiskCount = matrix.stream().filter(m -> "AT_RISK".equals(m.getComplianceStatus())).count();
        long needsReviewCount = matrix.stream().filter(m -> "NEEDS_REVIEW".equals(m.getComplianceStatus())).count();

        model.addAttribute("complianceMatrix", matrix);
        model.addAttribute("compliantCount", compliantCount);
        model.addAttribute("atRiskCount", atRiskCount);
        model.addAttribute("needsReviewCount", needsReviewCount);
        model.addAttribute("auditLogs", dashboardService.getRecentAuditLogs(15));
        return "auditor/compliance";
    }
}
