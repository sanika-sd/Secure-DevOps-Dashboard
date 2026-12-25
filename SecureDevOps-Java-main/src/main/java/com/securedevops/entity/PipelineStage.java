package com.securedevops.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "pipeline_stages")
public class PipelineStage {

    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "build_id", nullable = false)
    private PipelineBuild build;

    @Column(name = "stage_name", nullable = false, length = 100)
    private String stageName;

    @Column(name = "stage_order", nullable = false)
    private Integer stageOrder;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StageStatus status = StageStatus.PENDING;

    @Column(name = "duration_seconds")
    private Long durationSeconds = 0L;

    @Column(name = "error_details", columnDefinition = "TEXT")
    private String errorDetails;

    public PipelineStage() {
    }

    public PipelineStage(String id, String stageName, Integer stageOrder, StageStatus status) {
        this.id = id;
        this.stageName = stageName;
        this.stageOrder = stageOrder;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public PipelineBuild getBuild() { return build; }
    public void setBuild(PipelineBuild build) { this.build = build; }

    public String getStageName() { return stageName; }
    public void setStageName(String stageName) { this.stageName = stageName; }

    public Integer getStageOrder() { return stageOrder; }
    public void setStageOrder(Integer stageOrder) { this.stageOrder = stageOrder; }

    public StageStatus getStatus() { return status; }
    public void setStatus(StageStatus status) { this.status = status; }

    public Long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Long durationSeconds) { this.durationSeconds = durationSeconds; }

    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }
}
