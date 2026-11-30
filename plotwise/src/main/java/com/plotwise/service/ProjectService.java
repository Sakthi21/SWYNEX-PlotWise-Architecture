package com.plotwise.service;

import com.plotwise.dto.CreateProjectRequest;
import com.plotwise.dto.ProjectResponse;
import com.plotwise.dto.UpdateLandDetailsRequest;
import com.plotwise.dto.UpdateProjectRequirementsRequest;
import com.plotwise.exception.BadRequestException;
import com.plotwise.exception.ForbiddenOperationException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.*;
import com.plotwise.repository.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;
    private final ArchitectService architectService;

    public ProjectService(
            ProjectRepository projectRepository,
            UserService userService,
            ArchitectService architectService) {

        this.projectRepository = projectRepository;
        this.userService = userService;
        this.architectService = architectService;
    }

    @Transactional
    public ProjectResponse createProject(String customerEmail, CreateProjectRequest request) {
        User customer = userService.getActiveUserByEmail(customerEmail);

        Project project = new Project();
        project.setCustomer(customer);
        project.setTitle(request.getTitle().trim());
        project.setLatitude(request.getLatitude());
        project.setLongitude(request.getLongitude());
        project.setLocationAddress(request.getLocationAddress());
        project.setLandArea(request.getLandArea());
        project.setLandLength(request.getLandLength());
        project.setLandWidth(request.getLandWidth());
        project.setLandDimensions(resolveLandDimensions(
                request.getLandDimensions(), request.getLandLength(), request.getLandWidth()));
        project.setLandType(request.getLandType());
        project.setFacingDirection(request.getFacingDirection());
        project.setBudget(request.getBudget());
        project.setRequiredFloors(request.getRequiredFloors());
        project.setNumberOfBedrooms(request.getNumberOfBedrooms());
        project.setPreferredArchitecturalStyle(request.getPreferredArchitecturalStyle());
        project.setAdditionalRequirements(request.getAdditionalRequirements());
        project.setStatus(ProjectStatus.OPEN);
        project.setProgressPercentage(0);

        Project saved = projectRepository.save(project);
        return ProjectResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getCustomerProjects(String customerEmail) {
        User customer = userService.getActiveUserByEmail(customerEmail);
        return projectRepository.findByCustomerIdOrderByCreatedAtDesc(customer.getId())
                .stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getCustomerProjectById(String customerEmail, Long projectId) {
        Project project = getOwnedCustomerProject(customerEmail, projectId);
        return ProjectResponse.fromEntity(project);
    }

    @Transactional
    public ProjectResponse updateProject(
            String customerEmail,
            Long projectId,
            CreateProjectRequest request) {

        Project project = getOwnedCustomerProject(customerEmail, projectId);
        ensureProjectEditable(project);

        project.setTitle(request.getTitle().trim());
        project.setLatitude(request.getLatitude());
        project.setLongitude(request.getLongitude());
        project.setLocationAddress(request.getLocationAddress());
        project.setLandArea(request.getLandArea());
        project.setLandLength(request.getLandLength());
        project.setLandWidth(request.getLandWidth());
        project.setLandDimensions(resolveLandDimensions(
                request.getLandDimensions(), request.getLandLength(), request.getLandWidth()));
        project.setLandType(request.getLandType());
        project.setFacingDirection(request.getFacingDirection());
        project.setBudget(request.getBudget());
        project.setRequiredFloors(request.getRequiredFloors());
        project.setNumberOfBedrooms(request.getNumberOfBedrooms());
        project.setPreferredArchitecturalStyle(request.getPreferredArchitecturalStyle());
        project.setAdditionalRequirements(request.getAdditionalRequirements());

        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateLandDetails(
            String customerEmail,
            Long projectId,
            UpdateLandDetailsRequest request) {

        Project project = getOwnedCustomerProject(customerEmail, projectId);
        ensureProjectEditable(project);

        project.setLatitude(request.getLatitude());
        project.setLongitude(request.getLongitude());
        project.setLocationAddress(request.getLocationAddress());
        project.setLandArea(request.getLandArea());
        project.setLandLength(request.getLandLength());
        project.setLandWidth(request.getLandWidth());
        project.setLandDimensions(resolveLandDimensions(
                request.getLandDimensions(), request.getLandLength(), request.getLandWidth()));
        project.setLandType(request.getLandType());
        project.setFacingDirection(request.getFacingDirection());

        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse updateRequirements(
            String customerEmail,
            Long projectId,
            UpdateProjectRequirementsRequest request) {

        Project project = getOwnedCustomerProject(customerEmail, projectId);
        ensureProjectEditable(project);

        project.setTitle(request.getTitle().trim());
        project.setBudget(request.getBudget());
        project.setRequiredFloors(request.getRequiredFloors());
        project.setNumberOfBedrooms(request.getNumberOfBedrooms());
        project.setPreferredArchitecturalStyle(request.getPreferredArchitecturalStyle());
        project.setAdditionalRequirements(request.getAdditionalRequirements());

        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponse cancelProject(String customerEmail, Long projectId) {
        Project project = getOwnedCustomerProject(customerEmail, projectId);
        if (project.getStatus() == ProjectStatus.COMPLETED
                || project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BadRequestException(
                    "Project cannot be cancelled in status: " + project.getStatus()
            );
        }

        project.setStatus(ProjectStatus.CANCELLED);
        return ProjectResponse.fromEntity(projectRepository.save(project));
    }

    @Transactional
    public void deleteProject(String customerEmail, Long projectId) {
        Project project = getOwnedCustomerProject(customerEmail, projectId);
        if (project.getStatus() != ProjectStatus.OPEN) {
            throw new BadRequestException(
                    "Only OPEN projects without quotations or assignment can be deleted. Cancel instead."
            );
        }
        projectRepository.delete(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAvailableProjects(
            String architectEmail,
            LandType landType,
            BigDecimal minBudget,
            BigDecimal maxBudget,
            String style) {

        // Verify architect profile exists
        architectService.getArchitectByEmail(architectEmail);

        List<Project> available = projectRepository.findByStatusInOrderByCreatedAtDesc(
                List.of(ProjectStatus.OPEN, ProjectStatus.QUOTATIONS_RECEIVED)
        );

        return available.stream()
                .filter(p -> landType == null || p.getLandType() == landType)
                .filter(p -> minBudget == null || p.getBudget().compareTo(minBudget) >= 0)
                .filter(p -> maxBudget == null || p.getBudget().compareTo(maxBudget) <= 0)
                .filter(p -> style == null || style.isBlank()
                        || (p.getPreferredArchitecturalStyle() != null
                        && p.getPreferredArchitecturalStyle().toLowerCase()
                        .contains(style.trim().toLowerCase())))
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getAvailableProjectById(String architectEmail, Long projectId) {
        architectService.getArchitectByEmail(architectEmail);
        Project project = getProjectOrThrow(projectId);

        if (project.getStatus() != ProjectStatus.OPEN
                && project.getStatus() != ProjectStatus.QUOTATIONS_RECEIVED) {
            throw new ForbiddenOperationException("This project is no longer open for discovery");
        }
        return ProjectResponse.fromEntity(project);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAssignedProjects(String architectEmail) {
        Architect architect = architectService.getArchitectByEmail(architectEmail);
        return projectRepository.findByAssignedArchitectIdOrderByUpdatedAtDesc(architect.getId())
                .stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse getAssignedProjectById(String architectEmail, Long projectId) {
        Project project = getAssignedArchitectProject(architectEmail, projectId);
        return ProjectResponse.fromEntity(project);
    }

    public Project getProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Project not found with id: " + projectId
                ));
    }

    public Project getOwnedCustomerProject(String customerEmail, Long projectId) {
        User customer = userService.getActiveUserByEmail(customerEmail);
        Project project = getProjectOrThrow(projectId);
        if (!project.getCustomer().getId().equals(customer.getId())) {
            throw new ForbiddenOperationException("You do not have access to this project");
        }
        return project;
    }

    public Project getAssignedArchitectProject(String architectEmail, Long projectId) {
        Architect architect = architectService.getArchitectByEmail(architectEmail);
        Project project = getProjectOrThrow(projectId);
        if (project.getAssignedArchitect() == null
                || !project.getAssignedArchitect().getId().equals(architect.getId())) {
            throw new ForbiddenOperationException("This project is not assigned to you");
        }
        return project;
    }

    private void ensureProjectEditable(Project project) {
        if (project.getStatus() != ProjectStatus.OPEN
                && project.getStatus() != ProjectStatus.QUOTATIONS_RECEIVED) {
            throw new BadRequestException(
                    "Project details can only be updated before architect assignment"
            );
        }
    }

    private String resolveLandDimensions(String dimensions, Double length, Double width) {
        if (dimensions != null && !dimensions.isBlank()) {
            return dimensions.trim();
        }
        return String.format("%s x %s ft", length, width);
    }
}

