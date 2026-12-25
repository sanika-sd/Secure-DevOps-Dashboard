package com.securedevops.service;

import com.securedevops.entity.AuditLog;
import com.securedevops.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(String action, String details, String projectId) {
        String username = "SYSTEM";
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            username = auth.getName();
        }

        AuditLog log = new AuditLog();
        log.setId("a-" + UUID.randomUUID().toString().substring(0, 8));
        log.setUserName(username);
        log.setAction(action);
        log.setDetails(details);
        log.setProjectId(projectId);
        log.setTimestamp(LocalDateTime.now());

        auditLogRepository.save(log);
    }

    public List<AuditLog> getRecentLogs(int limit) {
        return auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, limit));
    }

    public List<AuditLog> getLogsByProject(String projectId) {
        return auditLogRepository.findByProjectIdOrderByTimestampDesc(projectId);
    }
}
