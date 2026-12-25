package com.securedevops.entity;

import java.util.List;

public enum Role {
    ROLE_ADMIN(
        "Administrator",
        "Full Administrative Control",
        "bg-danger",
        "bi-shield-shaded",
        "Unrestricted access across all dashboards, project management, scan execution, container controls, PDF reports, system settings, and audit trails.",
        List.of(
            "Create, edit, and archive software projects",
            "Trigger on-demand security scans (SonarQube, OWASP ZAP, GitLeaks, Dependency-Check) and CI/CD pipelines",
            "Inspect and resolve security vulnerability findings",
            "Start and stop Docker deployment containers",
            "Configure tool integrations, API credentials, and system settings",
            "View full audit log trails and download PDF compliance reports"
        ),
        "Privileged role: intended for DevSecOps leads and platform administrators who manage system integrations and security operations."
    ),
    ROLE_DEVELOPER(
        "Developer",
        "Operational Engineering Access",
        "bg-primary",
        "bi-code-slash",
        "Standard engineering access to manage software projects, trigger security scans and CI/CD builds, resolve findings, and control deployments.",
        List.of(
            "Create and manage software projects",
            "Trigger on-demand security scans and 8-stage CI/CD pipeline builds",
            "Inspect and resolve vulnerability findings with remediation notes",
            "Start and stop Docker deployment containers",
            "Download PDF compliance and pipeline reports"
        ),
        "Operational role: intended for software engineers actively building, scanning, and remediating project vulnerabilities."
    ),
    ROLE_AUDITOR(
        "Auditor",
        "Read-Only Compliance & Governance",
        "bg-info text-dark",
        "bi-eye-fill",
        "Independent oversight access to inspect security posture, findings, CI/CD logs, audit trails, and export compliance reports without modifying system state.",
        List.of(
            "View executive security dashboard, severity metrics, and OWASP Top 10 analytics",
            "Inspect project configurations, security scan histories, and vulnerability findings (read-only)",
            "Review CI/CD pipeline build histories, stages, and execution logs (read-only)",
            "Monitor Docker deployment status and inspect full immutable audit log trails",
            "Generate and download official PDF compliance & security audit reports"
        ),
        "Read-only restriction: cannot create/edit/archive projects, trigger scans or builds, resolve findings, control containers, or modify system settings."
    );

    private final String displayName;
    private final String accessLevel;
    private final String badgeClass;
    private final String iconClass;
    private final String description;
    private final List<String> permissions;
    private final String governanceNote;

    Role(String displayName,
         String accessLevel,
         String badgeClass,
         String iconClass,
         String description,
         List<String> permissions,
         String governanceNote) {
        this.displayName = displayName;
        this.accessLevel = accessLevel;
        this.badgeClass = badgeClass;
        this.iconClass = iconClass;
        this.description = description;
        this.permissions = permissions;
        this.governanceNote = governanceNote;
    }

    public String getDisplayName() { return displayName; }
    public String getAccessLevel() { return accessLevel; }
    public String getBadgeClass() { return badgeClass; }
    public String getIconClass() { return iconClass; }
    public String getDescription() { return description; }
    public List<String> getPermissions() { return permissions; }
    public String getGovernanceNote() { return governanceNote; }
}
