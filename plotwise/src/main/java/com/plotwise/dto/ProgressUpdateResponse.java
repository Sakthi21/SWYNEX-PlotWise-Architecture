package com.plotwise.dto;

import com.plotwise.model.ProgressStage;
import com.plotwise.model.ProjectProgressUpdate;

import java.time.LocalDateTime;

public class ProgressUpdateResponse {

    private Long id;
    private Long projectId;
    private Long architectId;
    private String architectName;
    private ProgressStage stage;
    private String milestoneTitle;
    private String description;
    private Integer progressPercentage;
    private String deliverableUrl;
    private LocalDateTime createdAt;

    public static ProgressUpdateResponse fromEntity(ProjectProgressUpdate update) {
        ProgressUpdateResponse response = new ProgressUpdateResponse();
        response.id = update.getId();
        response.projectId = update.getProject().getId();
        response.architectId = update.getArchitect().getId();
        response.architectName = update.getArchitect().getUser().getFullName();
        response.stage = update.getStage();
        response.milestoneTitle = update.getMilestoneTitle();
        response.description = update.getDescription();
        response.progressPercentage = update.getProgressPercentage();
        response.deliverableUrl = update.getDeliverableUrl();
        response.createdAt = update.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getArchitectId() {
        return architectId;
    }

    public String getArchitectName() {
        return architectName;
    }

    public ProgressStage getStage() {
        return stage;
    }

    public String getMilestoneTitle() {
        return milestoneTitle;
    }

    public String getDescription() {
        return description;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public String getDeliverableUrl() {
        return deliverableUrl;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

