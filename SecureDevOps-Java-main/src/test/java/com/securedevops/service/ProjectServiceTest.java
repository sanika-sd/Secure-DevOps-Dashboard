package com.securedevops.service;

import com.securedevops.dto.ProjectDto;
import com.securedevops.entity.Project;
import com.securedevops.entity.ProjectStatus;
import com.securedevops.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private SecurityFindingRepository findingRepository;

    @Mock
    private SecurityScanRepository scanRepository;

    @Mock
    private PipelineBuildRepository buildRepository;

    @Mock
    private PipelineStageRepository stageRepository;

    @Mock
    private DeploymentRepository deploymentRepository;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCreateProjectSuccess() {
        ProjectDto dto = new ProjectDto();
        dto.setName("Payment Gateway Microservice");
        dto.setDescription("Core payment gateway service");
        dto.setTechnology("Java");
        dto.setDefaultBranch("main");

        Project savedProject = new Project();
        savedProject.setId("p-12345678");
        savedProject.setName(dto.getName());
        savedProject.setStatus(ProjectStatus.ACTIVE);
        savedProject.setTechnology("Java");
        savedProject.setDefaultBranch("main");

        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);
        when(buildRepository.findByProjectIdOrderByStartTimeDesc(anyString())).thenReturn(Collections.emptyList());
        when(deploymentRepository.findByProjectId(anyString())).thenReturn(Collections.emptyList());

        Project result = projectService.createProject(dto);

        assertNotNull(result);
        assertEquals("p-12345678", result.getId());
        assertEquals("Payment Gateway Microservice", result.getName());
        verify(auditLogService, atLeastOnce()).log(anyString(), anyString(), anyString());
    }

    @Test
    void testArchiveProject() {
        Project project = new Project();
        project.setId("p-1001");
        project.setName("Test Project");
        project.setStatus(ProjectStatus.ACTIVE);

        when(projectRepository.findById("p-1001")).thenReturn(Optional.of(project));
        when(projectRepository.save(any(Project.class))).thenReturn(project);

        projectService.archiveProject("p-1001");

        assertEquals(ProjectStatus.ARCHIVED, project.getStatus());
        verify(auditLogService, times(1)).log(eq("PROJECT_ARCHIVED"), anyString(), eq("p-1001"));
    }
}
