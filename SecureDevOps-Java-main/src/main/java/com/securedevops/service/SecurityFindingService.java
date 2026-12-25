package com.securedevops.service;

import com.securedevops.dto.ResolveFindingDto;
import com.securedevops.entity.*;
import com.securedevops.exception.ResourceNotFoundException;
import com.securedevops.repository.SecurityFindingRepository;
import com.securedevops.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecurityFindingService {

    private final SecurityFindingRepository findingRepository;
    private final AuditLogService auditLogService;

    public SecurityFindingService(SecurityFindingRepository findingRepository, AuditLogService auditLogService) {
        this.findingRepository = findingRepository;
        this.auditLogService = auditLogService;
    }

    public List<SecurityFinding> getAllFindings() {
        if (SecurityUtils.shouldScopeToCurrentUser()) {
            return findingRepository.findByProjectCreatedByOrderByFirstDetectedDesc(SecurityUtils.getCurrentUsername().orElse(""));
        }
        return findingRepository.findAll(Sort.by(Sort.Direction.DESC, "firstDetected"));
    }

    public List<SecurityFinding> getFindingsByProject(String projectId) {
        return findingRepository.findByProjectId(projectId);
    }

    public Page<SecurityFinding> getFilteredFindings(String projectId, Severity severity, FindingStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "firstDetected"));

        if (SecurityUtils.shouldScopeToCurrentUser()) {
            String username = SecurityUtils.getCurrentUsername().orElse("");
            if (projectId != null && !projectId.isBlank()) {
                return findingRepository.findByProjectIdAndProjectCreatedBy(projectId, username, pageable);
            } else if (severity != null) {
                return findingRepository.findByProjectCreatedByAndSeverity(username, severity, pageable);
            } else if (status != null) {
                return findingRepository.findByProjectCreatedByAndStatus(username, status, pageable);
            }
            return findingRepository.findByProjectCreatedBy(username, pageable);
        }

        if (projectId != null && !projectId.isBlank()) {
            return findingRepository.findByProjectId(projectId, pageable);
        } else if (severity != null) {
            return findingRepository.findBySeverity(severity, pageable);
        } else if (status != null) {
            return findingRepository.findByStatus(status, pageable);
        }

        return findingRepository.findAll(pageable);
    }

    public SecurityFinding getFindingById(String id) {
        return findingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Security finding not found with ID: " + id));
    }

    @Transactional
    public SecurityFinding resolveFinding(ResolveFindingDto dto) {
        SecurityFinding finding = getFindingById(dto.getFindingId());
        finding.setStatus(FindingStatus.RESOLVED);
        finding.setResolutionNotes(dto.getResolutionNotes());
        finding.setLastUpdated(LocalDateTime.now());

        SecurityFinding updated = findingRepository.save(finding);

        auditLogService.log("FINDING_RESOLVED", 
                "Marked finding '" + updated.getTitle() + "' as RESOLVED. Notes: " + dto.getResolutionNotes(), 
                updated.getProject() != null ? updated.getProject().getId() : null);

        return updated;
    }

    @Transactional
    public SecurityFinding saveFinding(SecurityFinding finding) {
        return findingRepository.save(finding);
    }
}
