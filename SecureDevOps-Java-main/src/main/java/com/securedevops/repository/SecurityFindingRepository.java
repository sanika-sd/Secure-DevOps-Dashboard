package com.securedevops.repository;

import com.securedevops.entity.FindingStatus;
import com.securedevops.entity.SecurityFinding;
import com.securedevops.entity.Severity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityFindingRepository extends JpaRepository<SecurityFinding, String>, JpaSpecificationExecutor<SecurityFinding> {

    List<SecurityFinding> findByProjectId(String projectId);

    List<SecurityFinding> findByProjectCreatedByOrderByFirstDetectedDesc(String createdBy);

    long countBySeverity(Severity severity);

    long countByStatus(FindingStatus status);

    long countByProjectCreatedByAndSeverity(String createdBy, Severity severity);

    long countByProjectCreatedByAndStatus(String createdBy, FindingStatus status);

    long countByProjectIdAndSeverity(String projectId, Severity severity);

    long countByProjectIdAndStatus(String projectId, FindingStatus status);

    @Query("SELECT f.owaspCategory, COUNT(f) FROM SecurityFinding f WHERE f.owaspCategory IS NOT NULL GROUP BY f.owaspCategory")
    List<Object[]> countGroupByOwaspCategory();

    @Query("SELECT f.owaspCategory, COUNT(f) FROM SecurityFinding f WHERE f.project.createdBy = :createdBy AND f.owaspCategory IS NOT NULL GROUP BY f.owaspCategory")
    List<Object[]> countGroupByOwaspCategoryForUser(@Param("createdBy") String createdBy);

    @Query("SELECT f.severity, COUNT(f) FROM SecurityFinding f GROUP BY f.severity")
    List<Object[]> countGroupBySeverity();

    Page<SecurityFinding> findByProjectId(String projectId, Pageable pageable);

    Page<SecurityFinding> findBySeverity(Severity severity, Pageable pageable);

    Page<SecurityFinding> findByStatus(FindingStatus status, Pageable pageable);

    Page<SecurityFinding> findByProjectCreatedBy(String createdBy, Pageable pageable);

    Page<SecurityFinding> findByProjectIdAndProjectCreatedBy(String projectId, String createdBy, Pageable pageable);

    Page<SecurityFinding> findByProjectCreatedByAndSeverity(String createdBy, Severity severity, Pageable pageable);

    Page<SecurityFinding> findByProjectCreatedByAndStatus(String createdBy, FindingStatus status, Pageable pageable);
}
