package com.plotwise.dto;

import com.plotwise.model.ProjectStatus;
import java.util.List;

public class ProjectProgressOverviewResponse {

    private Long projectId;
    private String projectTitle;
    private ProjectStatus projectStatus;
    private Integer currentProgressPercentage;
    private String latestNotes;
    private List<ProgressUpdateResponse> updates;

    public ProjectProgressOverviewResponse(
            Long projectId,
            String projectTitle,
            ProjectStatus projectStatus,
            Integer currentProgressPercentage,
            String latestNotes,
            List<ProgressUpdateResponse> updates) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.projectStatus = projectStatus;
        this.currentProgressPercentage = currentProgressPercentage;
        this.latestNotes = latestNotes;
        this.updates = updates;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public ProjectStatus getProjectStatus() {
        return projectStatus;
    }

    public Integer getCurrentProgressPercentage() {
        return currentProgressPercentage;
    }

    public String getLatestNotes() {
        return latestNotes;
    }

    public List<ProgressUpdateResponse> getUpdates() {
        return updates;
    }
}

