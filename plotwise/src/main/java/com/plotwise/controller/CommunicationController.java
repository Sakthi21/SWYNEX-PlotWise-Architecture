package com.plotwise.controller;

import com.plotwise.dto.*;
import com.plotwise.service.CommunicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}")
public class CommunicationController {

    private final CommunicationService communicationService;

    public CommunicationController(CommunicationService communicationService) {
        this.communicationService = communicationService;
    }

    @PostMapping("/messages")
    public ResponseEntity<MessageResponse> sendMessage(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody MessageRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(communicationService.sendMessage(
                        authentication.getName(), projectId, request));
    }

    @GetMapping("/messages")
    public ResponseEntity<List<MessageResponse>> getProjectMessages(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                communicationService.getProjectMessages(authentication.getName(), projectId)
        );
    }

    @PatchMapping("/messages/read")
    public ResponseEntity<ApiMessageResponse> markMessagesAsRead(
            Authentication authentication,
            @PathVariable Long projectId) {

        int updated = communicationService.markMessagesAsRead(authentication.getName(), projectId);
        return ResponseEntity.ok(
                new ApiMessageResponse("Marked " + updated + " message(s) as read")
        );
    }

    @PostMapping("/video-calls")
    public ResponseEntity<VideoCallResponse> scheduleVideoCall(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody VideoCallRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(communicationService.scheduleVideoCall(
                        authentication.getName(), projectId, request));
    }

    @GetMapping("/video-calls")
    public ResponseEntity<List<VideoCallResponse>> getProjectVideoCalls(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                communicationService.getProjectVideoCalls(authentication.getName(), projectId)
        );
    }

    @PatchMapping("/video-calls/{sessionId}/status")
    public ResponseEntity<VideoCallResponse> updateVideoCallStatus(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long sessionId,
            @Valid @RequestBody VideoCallStatusUpdateRequest request) {

        return ResponseEntity.ok(
                communicationService.updateVideoCallStatus(
                        authentication.getName(), projectId, sessionId, request)
        );
    }
}

