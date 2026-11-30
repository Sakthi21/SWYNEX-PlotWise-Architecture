package com.plotwise.dto;

import com.plotwise.model.VideoCallSession;
import com.plotwise.model.VideoCallStatus;

import java.time.LocalDateTime;

public class VideoCallResponse {

    private Long id;
    private Long projectId;
    private Long initiatorId;
    private String initiatorName;
    private Long participantId;
    private String participantName;
    private LocalDateTime scheduledAt;
    private VideoCallStatus status;
    private String meetingProvider;
    private String externalRoomReference;
    private String notes;
    private LocalDateTime createdAt;

    public static VideoCallResponse fromEntity(VideoCallSession session) {
        VideoCallResponse response = new VideoCallResponse();
        response.id = session.getId();
        response.projectId = session.getProject().getId();
        response.initiatorId = session.getInitiator().getId();
        response.initiatorName = session.getInitiator().getFullName();
        response.participantId = session.getParticipant().getId();
        response.participantName = session.getParticipant().getFullName();
        response.scheduledAt = session.getScheduledAt();
        response.status = session.getStatus();
        response.meetingProvider = session.getMeetingProvider();
        response.externalRoomReference = session.getExternalRoomReference();
        response.notes = session.getNotes();
        response.createdAt = session.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getInitiatorId() {
        return initiatorId;
    }

    public String getInitiatorName() {
        return initiatorName;
    }

    public Long getParticipantId() {
        return participantId;
    }

    public String getParticipantName() {
        return participantName;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public VideoCallStatus getStatus() {
        return status;
    }

    public String getMeetingProvider() {
        return meetingProvider;
    }

    public String getExternalRoomReference() {
        return externalRoomReference;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

