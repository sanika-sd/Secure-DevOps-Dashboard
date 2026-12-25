package com.securedevops.controller;

import com.securedevops.service.AuditLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping({"/audit-logs", "/audit"})
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String listAuditLogs(Model model) {
        model.addAttribute("auditLogs", auditLogService.getRecentLogs(100));
        return "audit/list";
    }
}
