package com.plotwise.dto;

import com.plotwise.model.VideoCallStatus;
import jakarta.validation.constraints.NotNull;

public class VideoCallStatusUpdateRequest {

    @NotNull(message = "Video call status is required")
    private VideoCallStatus status;

    private String externalRoomReference;

    private String notes;

    public VideoCallStatus getStatus() {
        return status;
    }

    public void setStatus(VideoCallStatus status) {
        this.status = status;
    }

    public String getExternalRoomReference() {
        return externalRoomReference;
    }

    public void setExternalRoomReference(String externalRoomReference) {
        this.externalRoomReference = externalRoomReference;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

