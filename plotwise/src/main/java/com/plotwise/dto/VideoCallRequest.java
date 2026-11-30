package com.plotwise.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class VideoCallRequest {

    @NotNull(message = "Scheduled date and time is required")
    private LocalDateTime scheduledAt;

    private String meetingProvider;

    private String notes;

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public String getMeetingProvider() {
        return meetingProvider;
    }

    public void setMeetingProvider(String meetingProvider) {
        this.meetingProvider = meetingProvider;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

