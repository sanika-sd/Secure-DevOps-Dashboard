package com.securedevops.repository;

import com.securedevops.entity.Project;
import com.securedevops.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, String> {
    List<Project> findByStatus(ProjectStatus status);
    long countByStatus(ProjectStatus status);
    List<Project> findByCreatedByOrderByCreatedAtDesc(String createdBy);
    List<Project> findByCreatedByAndStatus(String createdBy, ProjectStatus status);
    long countByCreatedBy(String createdBy);
}
