package com.securedevops.repository;

import com.securedevops.entity.PipelineStage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PipelineStageRepository extends JpaRepository<PipelineStage, String> {
    List<PipelineStage> findByBuildIdOrderByStageOrderAsc(String buildId);
}
