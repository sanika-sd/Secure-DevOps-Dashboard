package com.securedevops.reports;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.securedevops.entity.PipelineBuild;
import com.securedevops.entity.Project;
import com.securedevops.entity.SecurityFinding;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class PdfReportGenerator {

    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.DARK_GRAY);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(40, 116, 166));
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font BODY_FONT = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
    private static final Font META_FONT = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);

    public byte[] generateSecurityAuditReport(Project project, List<SecurityFinding> findings) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Header Banner
            Paragraph title = new Paragraph("Full Security Audit Report", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph projectInfo = new Paragraph("Project: " + (project != null ? project.getName() : "All Registered Projects"), SUBTITLE_FONT);
            projectInfo.setSpacingAfter(10);
            document.add(projectInfo);

            Paragraph meta = new Paragraph("Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + " | Target Environment: Production", META_FONT);
            meta.setSpacingAfter(20);
            document.add(meta);

            // Table of Findings
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2.5f, 1.2f, 1.2f, 2.5f, 1.5f});

            addTableHeader(table, new String[]{"Finding Title", "Severity", "Status", "CWE / OWASP Category", "Detection Source"});

            for (SecurityFinding finding : findings) {
                table.addCell(new Phrase(finding.getTitle(), BODY_FONT));
                table.addCell(new Phrase(finding.getSeverity().name(), BODY_FONT));
                table.addCell(new Phrase(finding.getStatus().name(), BODY_FONT));
                table.addCell(new Phrase(finding.getCweId() + " - " + (finding.getOwaspCategory() != null ? finding.getOwaspCategory() : "N/A"), BODY_FONT));
                table.addCell(new Phrase(finding.getDetectionSource(), BODY_FONT));
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF Security Audit Report", e);
        }

        return out.toByteArray();
    }

    public byte[] generateOwaspComplianceReport(Project project, List<SecurityFinding> findings) {
        return generateSecurityAuditReport(project, findings);
    }

    public byte[] generateCweReport(Project project, List<SecurityFinding> findings) {
        return generateSecurityAuditReport(project, findings);
    }

    public byte[] generatePipelineSummaryReport(Project project, List<PipelineBuild> builds) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph title = new Paragraph("CI/CD Pipeline Execution Report", TITLE_FONT);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph projectInfo = new Paragraph("Project: " + (project != null ? project.getName() : "All Projects"), SUBTITLE_FONT);
            projectInfo.setSpacingAfter(15);
            document.add(projectInfo);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.5f, 2.5f, 1.5f, 2.0f, 1.5f});

            addTableHeader(table, new String[]{"Build #", "Jenkins Job Name", "Status", "Triggered By", "Duration (s)"});

            for (PipelineBuild build : builds) {
                table.addCell(new Phrase("#" + build.getBuildNumber(), BODY_FONT));
                table.addCell(new Phrase(build.getJenkinsJobName(), BODY_FONT));
                table.addCell(new Phrase(build.getStatus().name(), BODY_FONT));
                table.addCell(new Phrase(build.getTriggeredBy(), BODY_FONT));
                table.addCell(new Phrase(build.getDurationSeconds() + "s", BODY_FONT));
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF Pipeline Summary Report", e);
        }

        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String[] headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setBackgroundColor(new Color(27, 38, 59));
            cell.setPadding(6);
            table.addCell(cell);
        }
    }
}
