package com.securedevops.repository;

import com.securedevops.entity.PipelineBuild;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PipelineBuildRepository extends JpaRepository<PipelineBuild, String> {
    List<PipelineBuild> findByProjectIdOrderByStartTimeDesc(String projectId);
    List<PipelineBuild> findAllByOrderByStartTimeDesc(Pageable pageable);
    List<PipelineBuild> findByProjectCreatedByOrderByStartTimeDesc(String createdBy, Pageable pageable);
    List<PipelineBuild> findTop10ByOrderByStartTimeDesc();
}
