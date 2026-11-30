package com.plotwise.dto;

import com.plotwise.model.ProgressStage;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ProgressUpdateRequest {

    @NotNull(message = "Progress stage is required")
    private ProgressStage stage;

    @NotBlank(message = "Milestone title is required")
    private String milestoneTitle;

    @NotBlank(message = "Progress description is required")
    private String description;

    @NotNull(message = "Progress percentage is required")
    @Min(value = 0, message = "Progress percentage cannot be less than 0")
    @Max(value = 100, message = "Progress percentage cannot exceed 100")
    private Integer progressPercentage;

    private String deliverableUrl;

    private boolean markCompleted;

    public ProgressStage getStage() {
        return stage;
    }

    public void setStage(ProgressStage stage) {
        this.stage = stage;
    }

    public String getMilestoneTitle() {
        return milestoneTitle;
    }

    public void setMilestoneTitle(String milestoneTitle) {
        this.milestoneTitle = milestoneTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }

    public String getDeliverableUrl() {
        return deliverableUrl;
    }

    public void setDeliverableUrl(String deliverableUrl) {
        this.deliverableUrl = deliverableUrl;
    }

    public boolean isMarkCompleted() {
        return markCompleted;
    }

    public void setMarkCompleted(boolean markCompleted) {
        this.markCompleted = markCompleted;
    }
}

