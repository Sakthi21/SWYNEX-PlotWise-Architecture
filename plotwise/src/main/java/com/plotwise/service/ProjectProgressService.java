package com.plotwise.service;

import com.plotwise.dto.ProgressUpdateRequest;
import com.plotwise.dto.ProgressUpdateResponse;
import com.plotwise.dto.ProjectProgressOverviewResponse;
import com.plotwise.exception.BadRequestException;
import com.plotwise.model.Architect;
import com.plotwise.model.Project;
import com.plotwise.model.ProjectProgressUpdate;
import com.plotwise.model.ProjectStatus;
import com.plotwise.repository.ProjectProgressUpdateRepository;
import com.plotwise.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectProgressService {

    private final ProjectProgressUpdateRepository progressUpdateRepository;
    private final ProjectRepository projectRepository;
    private final ProjectService projectService;
    private final ArchitectService architectService;

    public ProjectProgressService(
            ProjectProgressUpdateRepository progressUpdateRepository,
            ProjectRepository projectRepository,
            ProjectService projectService,
            ArchitectService architectService) {

        this.progressUpdateRepository = progressUpdateRepository;
        this.projectRepository = projectRepository;
        this.projectService = projectService;
        this.architectService = architectService;
    }

    @Transactional
    public ProgressUpdateResponse addProgressUpdate(
            String architectEmail,
            Long projectId,
            ProgressUpdateRequest request) {

        Architect architect = architectService.getArchitectByEmail(architectEmail);
        Project project = projectService.getAssignedArchitectProject(architectEmail, projectId);

        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BadRequestException("Cannot update progress for a cancelled project");
        }

        ProjectProgressUpdate update = new ProjectProgressUpdate();
        update.setProject(project);
        update.setArchitect(architect);
        update.setStage(request.getStage());
        update.setMilestoneTitle(request.getMilestoneTitle().trim());
        update.setDescription(request.getDescription().trim());
        update.setProgressPercentage(request.getProgressPercentage());
        update.setDeliverableUrl(request.getDeliverableUrl());

        ProjectProgressUpdate savedUpdate = progressUpdateRepository.save(update);

        project.setProgressPercentage(request.getProgressPercentage());
        project.setProgressNotes(
                request.getMilestoneTitle().trim() + ": " + request.getDescription().trim()
        );

        if (request.isMarkCompleted() || request.getProgressPercentage() == 100) {
            project.setStatus(ProjectStatus.COMPLETED);
            project.setProgressPercentage(100);
            project.setCompletedAt(LocalDateTime.now());
        } else if (project.getStatus() == ProjectStatus.ASSIGNED) {
            project.setStatus(ProjectStatus.IN_PROGRESS);
        }

        projectRepository.save(project);
        return ProgressUpdateResponse.fromEntity(savedUpdate);
    }

    @Transactional(readOnly = true)
    public ProjectProgressOverviewResponse getCustomerProjectProgress(
            String customerEmail,
            Long projectId) {

        Project project = projectService.getOwnedCustomerProject(customerEmail, projectId);
        return buildOverview(project);
    }

    @Transactional(readOnly = true)
    public ProjectProgressOverviewResponse getArchitectProjectProgress(
            String architectEmail,
            Long projectId) {

        Project project = projectService.getAssignedArchitectProject(architectEmail, projectId);
        return buildOverview(project);
    }

    private ProjectProgressOverviewResponse buildOverview(Project project) {
        List<ProgressUpdateResponse> updates = progressUpdateRepository
                .findByProjectIdOrderByCreatedAtDesc(project.getId())
                .stream()
                .map(ProgressUpdateResponse::fromEntity)
                .toList();

        return new ProjectProgressOverviewResponse(
                project.getId(),
                project.getTitle(),
                project.getStatus(),
                project.getProgressPercentage(),
                project.getProgressNotes(),
                updates
        );
    }
}

