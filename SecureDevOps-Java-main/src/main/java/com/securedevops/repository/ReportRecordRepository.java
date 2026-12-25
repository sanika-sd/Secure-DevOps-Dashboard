package com.securedevops.repository;

import com.securedevops.entity.ReportRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportRecordRepository extends JpaRepository<ReportRecord, String> {
    List<ReportRecord> findByProjectIdOrderByGeneratedAtDesc(String projectId);
    List<ReportRecord> findAllByOrderByGeneratedAtDesc(Pageable pageable);
}
