package com.plotwise.service;

import com.plotwise.dto.*;
import com.plotwise.exception.BadRequestException;
import com.plotwise.exception.ForbiddenOperationException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.*;
import com.plotwise.repository.CommunicationMessageRepository;
import com.plotwise.repository.VideoCallSessionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommunicationService {

    private final CommunicationMessageRepository messageRepository;
    private final VideoCallSessionRepository videoCallRepository;
    private final ProjectService projectService;
    private final UserService userService;

    public CommunicationService(
            CommunicationMessageRepository messageRepository,
            VideoCallSessionRepository videoCallRepository,
            ProjectService projectService,
            UserService userService) {

        this.messageRepository = messageRepository;
        this.videoCallRepository = videoCallRepository;
        this.projectService = projectService;
        this.userService = userService;
    }

    @Transactional
    public MessageResponse sendMessage(
            String senderEmail,
            Long projectId,
            MessageRequest request) {

        User sender = userService.getActiveUserByEmail(senderEmail);
        Project project = getProjectWithAssignedArchitectOrThrow(projectId);
        User receiver = resolveCounterparty(project, sender);

        CommunicationMessage msg = new CommunicationMessage();
        msg.setProject(project);
        msg.setSender(sender);
        msg.setReceiver(receiver);
        msg.setMessage(request.getMessage().trim());
        msg.setRead(false);

        return MessageResponse.fromEntity(messageRepository.save(msg));
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getProjectMessages(String userEmail, Long projectId) {
        User user = userService.getActiveUserByEmail(userEmail);
        Project project = projectService.getProjectOrThrow(projectId);
        verifyParticipantOrAdmin(project, user);

        return messageRepository.findByProjectIdOrderBySentAtAsc(projectId)
                .stream()
                .map(MessageResponse::fromEntity)
                .toList();
    }

    @Transactional
    public int markMessagesAsRead(String userEmail, Long projectId) {
        User user = userService.getActiveUserByEmail(userEmail);
        Project project = getProjectWithAssignedArchitectOrThrow(projectId);
        resolveCounterparty(project, user);

        List<CommunicationMessage> unread = messageRepository
                .findByProjectIdAndReceiverIdAndIsReadFalse(projectId, user.getId());

        for (CommunicationMessage message : unread) {
            message.setRead(true);
        }
        messageRepository.saveAll(unread);
        return unread.size();
    }

    @Transactional
    public VideoCallResponse scheduleVideoCall(
            String userEmail,
            Long projectId,
            VideoCallRequest request) {

        User initiator = userService.getActiveUserByEmail(userEmail);
        Project project = getProjectWithAssignedArchitectOrThrow(projectId);
        User participant = resolveCounterparty(project, initiator);

        VideoCallSession session = new VideoCallSession();
        session.setProject(project);
        session.setInitiator(initiator);
        session.setParticipant(participant);
        session.setScheduledAt(request.getScheduledAt());
        session.setStatus(VideoCallStatus.REQUESTED);
        session.setMeetingProvider(request.getMeetingProvider());
        session.setNotes(request.getNotes());

        return VideoCallResponse.fromEntity(videoCallRepository.save(session));
    }

    @Transactional(readOnly = true)
    public List<VideoCallResponse> getProjectVideoCalls(String userEmail, Long projectId) {
        User user = userService.getActiveUserByEmail(userEmail);
        Project project = projectService.getProjectOrThrow(projectId);
        verifyParticipantOrAdmin(project, user);

        return videoCallRepository.findByProjectIdOrderByScheduledAtDesc(projectId)
                .stream()
                .map(VideoCallResponse::fromEntity)
                .toList();
    }

    @Transactional
    public VideoCallResponse updateVideoCallStatus(
            String userEmail,
            Long projectId,
            Long sessionId,
            VideoCallStatusUpdateRequest request) {

        User user = userService.getActiveUserByEmail(userEmail);
        Project project = getProjectWithAssignedArchitectOrThrow(projectId);
        resolveCounterparty(project, user);

        VideoCallSession session = videoCallRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Video call session not found with id: " + sessionId
                ));

        if (!session.getProject().getId().equals(project.getId())) {
            throw new BadRequestException("Video call session does not belong to this project");
        }

        session.setStatus(request.getStatus());
        if (request.getExternalRoomReference() != null) {
            session.setExternalRoomReference(request.getExternalRoomReference());
        }
        if (request.getNotes() != null) {
            session.setNotes(request.getNotes());
        }

        return VideoCallResponse.fromEntity(videoCallRepository.save(session));
    }

    private Project getProjectWithAssignedArchitectOrThrow(Long projectId) {
        Project project = projectService.getProjectOrThrow(projectId);
        if (project.getAssignedArchitect() == null) {
            throw new BadRequestException(
                    "Communication is only available after an architect is selected and assigned to the project"
            );
        }
        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BadRequestException("Communication is closed for cancelled projects");
        }
        return project;
    }

    private User resolveCounterparty(Project project, User actor) {
        Long customerId = project.getCustomer().getId();
        Long architectUserId = project.getAssignedArchitect().getUser().getId();

        if (actor.getId().equals(customerId)) {
            return project.getAssignedArchitect().getUser();
        }
        if (actor.getId().equals(architectUserId)) {
            return project.getCustomer();
        }
        throw new ForbiddenOperationException(
                "Only the project customer and assigned architect can communicate on this project"
        );
    }

    private void verifyParticipantOrAdmin(Project project, User actor) {
        if ("ADMIN".equalsIgnoreCase(actor.getRole())) {
            return;
        }
        if (project.getAssignedArchitect() == null) {
            throw new ForbiddenOperationException(
                    "Project does not have an assigned architect yet"
            );
        }
        resolveCounterparty(project, actor);
    }
}

