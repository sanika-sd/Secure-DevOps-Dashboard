package com.securedevops.repository;

import com.securedevops.entity.SecurityScan;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SecurityScanRepository extends JpaRepository<SecurityScan, String> {
    List<SecurityScan> findByProjectIdOrderByStartedAtDesc(String projectId);
    List<SecurityScan> findAllByOrderByStartedAtDesc(Pageable pageable);
    List<SecurityScan> findByProjectCreatedByOrderByStartedAtDesc(String createdBy, Pageable pageable);
}
