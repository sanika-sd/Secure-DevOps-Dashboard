package com.securedevops.repository;

import com.securedevops.entity.Deployment;
import com.securedevops.entity.DeploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeploymentRepository extends JpaRepository<Deployment, String> {
    List<Deployment> findByProjectId(String projectId);
    List<Deployment> findByProjectCreatedBy(String createdBy);
    List<Deployment> findByStatus(DeploymentStatus status);
    long countByStatus(DeploymentStatus status);
    long countByProjectCreatedByAndStatus(String createdBy, DeploymentStatus status);
}
