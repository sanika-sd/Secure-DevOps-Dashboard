package com.securedevops.service;

import com.securedevops.dto.ResolveFindingDto;
import com.securedevops.entity.FindingStatus;
import com.securedevops.entity.Project;
import com.securedevops.entity.SecurityFinding;
import com.securedevops.repository.SecurityFindingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SecurityFindingServiceTest {

    @Mock
    private SecurityFindingRepository findingRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private SecurityFindingService findingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testResolveFindingSuccess() {
        SecurityFinding finding = new SecurityFinding();
        finding.setId("f-8001");
        finding.setTitle("SQL Injection in Search Query");
        finding.setStatus(FindingStatus.OPEN);
        
        Project project = new Project();
        project.setId("p-1001");
        finding.setProject(project);

        when(findingRepository.findById("f-8001")).thenReturn(Optional.of(finding));
        when(findingRepository.save(any(SecurityFinding.class))).thenReturn(finding);

        ResolveFindingDto dto = new ResolveFindingDto();
        dto.setFindingId("f-8001");
        dto.setResolutionNotes("Replaced dynamic concatenation with PreparedStatement placeholders");

        SecurityFinding resolved = findingService.resolveFinding(dto);

        assertEquals(FindingStatus.RESOLVED, resolved.getStatus());
        assertEquals("Replaced dynamic concatenation with PreparedStatement placeholders", resolved.getResolutionNotes());
        verify(auditLogService, times(1)).log(eq("FINDING_RESOLVED"), anyString(), eq("p-1001"));
    }
}
