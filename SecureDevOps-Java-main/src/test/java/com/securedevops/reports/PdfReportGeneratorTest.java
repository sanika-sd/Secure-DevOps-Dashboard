package com.securedevops.reports;

import com.securedevops.entity.Project;
import com.securedevops.entity.SecurityFinding;
import com.securedevops.entity.Severity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PdfReportGeneratorTest {

    private final PdfReportGenerator pdfReportGenerator = new PdfReportGenerator();

    @Test
    void testGenerateSecurityAuditReportNotEmpty() {
        Project project = new Project();
        project.setId("p-1001");
        project.setName("Test E-Commerce Service");

        SecurityFinding finding = new SecurityFinding();
        finding.setTitle("SQL Injection");
        finding.setSeverity(Severity.CRITICAL);
        finding.setStatus(com.securedevops.entity.FindingStatus.OPEN);
        finding.setDetectionSource("SonarQube");
        finding.setCweId("CWE-89");

        byte[] pdfContent = pdfReportGenerator.generateSecurityAuditReport(project, List.of(finding));

        assertNotNull(pdfContent);
        assertTrue(pdfContent.length > 0);
        // PDF header magic bytes '%PDF'
        assertEquals('%', (char) pdfContent[0]);
        assertEquals('P', (char) pdfContent[1]);
        assertEquals('D', (char) pdfContent[2]);
        assertEquals('F', (char) pdfContent[3]);
    }
}
