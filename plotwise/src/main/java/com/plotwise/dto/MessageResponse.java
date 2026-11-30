package com.plotwise.dto;

import com.plotwise.model.CommunicationMessage;

import java.time.LocalDateTime;

public class MessageResponse {

    private Long id;
    private Long projectId;
    private Long senderId;
    private String senderName;
    private String senderRole;
    private Long receiverId;
    private String receiverName;
    private String receiverRole;
    private String message;
    private boolean read;
    private LocalDateTime sentAt;

    public static MessageResponse fromEntity(CommunicationMessage entity) {
        MessageResponse response = new MessageResponse();
        response.id = entity.getId();
        response.projectId = entity.getProject().getId();
        response.senderId = entity.getSender().getId();
        response.senderName = entity.getSender().getFullName();
        response.senderRole = entity.getSender().getRole();
        response.receiverId = entity.getReceiver().getId();
        response.receiverName = entity.getReceiver().getFullName();
        response.receiverRole = entity.getReceiver().getRole();
        response.message = entity.getMessage();
        response.read = entity.isRead();
        response.sentAt = entity.getSentAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getSenderId() {
        return senderId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderRole() {
        return senderRole;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverRole() {
        return receiverRole;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}

