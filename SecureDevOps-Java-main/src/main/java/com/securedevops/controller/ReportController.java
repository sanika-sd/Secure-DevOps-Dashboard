package com.securedevops.controller;

import com.securedevops.entity.PipelineBuild;
import com.securedevops.entity.Project;
import com.securedevops.entity.SecurityFinding;
import com.securedevops.reports.PdfReportGenerator;
import com.securedevops.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ProjectService projectService;
    private final SecurityFindingService findingService;
    private final PipelineService pipelineService;
    private final PdfReportGenerator pdfReportGenerator;
    private final AuditLogService auditLogService;

    public ReportController(ProjectService projectService,
                            SecurityFindingService findingService,
                            PipelineService pipelineService,
                            PdfReportGenerator pdfReportGenerator,
                            AuditLogService auditLogService) {
        this.projectService = projectService;
        this.findingService = findingService;
        this.pipelineService = pipelineService;
        this.pdfReportGenerator = pdfReportGenerator;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String listReports(Model model) {
        model.addAttribute("projects", projectService.getAllProjects());
        return "reports/list";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadReport(@RequestParam String type,
                                                  @RequestParam(required = false) String projectId) {
        Project project = (projectId != null && !projectId.isBlank()) ? projectService.getProjectById(projectId) : null;
        List<SecurityFinding> findings = (projectId != null && !projectId.isBlank()) ?
                findingService.getFindingsByProject(projectId) : findingService.getAllFindings();
        List<PipelineBuild> builds = (projectId != null && !projectId.isBlank()) ?
                pipelineService.getBuildsByProject(projectId) : pipelineService.getRecentBuilds(50);

        byte[] pdfBytes;
        String fileName;

        switch (type) {
            case "OWASP_COMPLIANCE" -> {
                pdfBytes = pdfReportGenerator.generateOwaspComplianceReport(project, findings);
                fileName = "OWASP_Compliance_Report.pdf";
            }
            case "CWE_TOP_25" -> {
                pdfBytes = pdfReportGenerator.generateCweReport(project, findings);
                fileName = "CWE_Top25_Report.pdf";
            }
            case "PIPELINE_SUMMARY" -> {
                pdfBytes = pdfReportGenerator.generatePipelineSummaryReport(project, builds);
                fileName = "CICD_Pipeline_Summary_Report.pdf";
            }
            default -> {
                pdfBytes = pdfReportGenerator.generateSecurityAuditReport(project, findings);
                fileName = "Full_Security_Audit_Report.pdf";
            }
        }

        auditLogService.log("REPORT_GENERATED", "Downloaded PDF Report (" + type + ") for " + (project != null ? project.getName() : "All Projects"), projectId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
