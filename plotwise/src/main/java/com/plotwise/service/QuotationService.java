package com.plotwise.service;

import com.plotwise.dto.*;
import com.plotwise.exception.BadRequestException;
import com.plotwise.exception.DuplicateResourceException;
import com.plotwise.exception.ForbiddenOperationException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.*;
import com.plotwise.repository.ProjectRepository;
import com.plotwise.repository.QuotationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class QuotationService {

    private final QuotationRepository quotationRepository;
    private final ProjectRepository projectRepository;
    private final ProjectService projectService;
    private final ArchitectService architectService;

    public QuotationService(
            QuotationRepository quotationRepository,
            ProjectRepository projectRepository,
            ProjectService projectService,
            ArchitectService architectService) {

        this.quotationRepository = quotationRepository;
        this.projectRepository = projectRepository;
        this.projectService = projectService;
        this.architectService = architectService;
    }

    @Transactional
    public QuotationResponse submitQuotation(
            String architectEmail,
            Long projectId,
            QuotationRequest request) {

        Architect architect = architectService.getArchitectByEmail(architectEmail);
        if (!architect.isApproved()) {
            throw new ForbiddenOperationException(
                    "Only approved architects can submit quotations. Current status: "
                            + architect.getVerificationStatus()
            );
        }

        Project project = projectService.getProjectOrThrow(projectId);
        if (project.getStatus() != ProjectStatus.OPEN
                && project.getStatus() != ProjectStatus.QUOTATIONS_RECEIVED) {
            throw new BadRequestException(
                    "Project is not accepting quotations in status: " + project.getStatus()
            );
        }

        if (quotationRepository.existsByProjectIdAndArchitectIdAndStatus(
                projectId, architect.getId(), QuotationStatus.PENDING)) {
            throw new DuplicateResourceException(
                    "You already have a pending quotation for this project"
            );
        }

        Quotation quotation = new Quotation();
        quotation.setProject(project);
        quotation.setArchitect(architect);
        applyQuotationFields(quotation, request);
        quotation.setStatus(QuotationStatus.PENDING);

        Quotation saved = quotationRepository.save(quotation);

        if (project.getStatus() == ProjectStatus.OPEN) {
            project.setStatus(ProjectStatus.QUOTATIONS_RECEIVED);
            projectRepository.save(project);
        }

        return QuotationResponse.fromEntity(saved);
    }

    @Transactional(readOnly = true)
    public List<QuotationResponse> getArchitectQuotations(
            String architectEmail,
            QuotationStatus status) {

        Architect architect = architectService.getArchitectByEmail(architectEmail);
        List<Quotation> quotations = (status != null)
                ? quotationRepository.findByArchitectIdAndStatusOrderBySubmittedAtDesc(
                        architect.getId(), status)
                : quotationRepository.findByArchitectIdOrderBySubmittedAtDesc(architect.getId());

        return quotations.stream()
                .map(QuotationResponse::fromEntity)
                .toList();
    }

    @Transactional
    public QuotationResponse updateQuotation(
            String architectEmail,
            Long quotationId,
            QuotationRequest request) {

        Architect architect = architectService.getArchitectByEmail(architectEmail);
        if (!architect.isApproved()) {
            throw new ForbiddenOperationException("Only approved architects can update quotations");
        }

        Quotation quotation = getOwnedQuotation(architect.getId(), quotationId);
        if (quotation.getStatus() != QuotationStatus.PENDING) {
            throw new BadRequestException("Only PENDING quotations can be updated");
        }

        Project project = quotation.getProject();
        if (project.getStatus() != ProjectStatus.OPEN
                && project.getStatus() != ProjectStatus.QUOTATIONS_RECEIVED) {
            throw new BadRequestException("Cannot update quotation after project assignment or closure");
        }

        applyQuotationFields(quotation, request);
        return QuotationResponse.fromEntity(quotationRepository.save(quotation));
    }

    @Transactional
    public QuotationResponse withdrawQuotation(String architectEmail, Long quotationId) {
        Architect architect = architectService.getArchitectByEmail(architectEmail);
        Quotation quotation = getOwnedQuotation(architect.getId(), quotationId);

        if (quotation.getStatus() != QuotationStatus.PENDING) {
            throw new BadRequestException("Only PENDING quotations can be withdrawn");
        }

        quotation.setStatus(QuotationStatus.WITHDRAWN);
        return QuotationResponse.fromEntity(quotationRepository.save(quotation));
    }

    @Transactional(readOnly = true)
    public List<QuotationResponse> getCustomerProjectQuotations(
            String customerEmail,
            Long projectId,
            String sortBy) {

        projectService.getOwnedCustomerProject(customerEmail, projectId);
        return fetchSortedProjectQuotations(projectId, sortBy);
    }

    @Transactional(readOnly = true)
    public QuotationComparisonResponse compareQuotations(
            String customerEmail,
            Long projectId,
            String sortBy) {

        Project project = projectService.getOwnedCustomerProject(customerEmail, projectId);
        List<QuotationResponse> quotations = fetchSortedProjectQuotations(projectId, sortBy);

        List<QuotationResponse> activeQuotations = quotations.stream()
                .filter(q -> q.getStatus() != QuotationStatus.WITHDRAWN)
                .toList();

        BigDecimal lowestCost = activeQuotations.stream()
                .map(QuotationResponse::getEstimatedCost)
                .min(Comparator.naturalOrder())
                .orElse(null);

        BigDecimal highestCost = activeQuotations.stream()
                .map(QuotationResponse::getEstimatedCost)
                .max(Comparator.naturalOrder())
                .orElse(null);

        Integer shortestDuration = activeQuotations.stream()
                .map(QuotationResponse::getEstimatedDurationDays)
                .min(Comparator.naturalOrder())
                .orElse(null);

        return new QuotationComparisonResponse(
                project.getId(),
                project.getTitle(),
                project.getBudget(),
                activeQuotations.size(),
                lowestCost,
                highestCost,
                shortestDuration,
                quotations
        );
    }

    @Transactional
    public QuotationAcceptanceResponse acceptQuotation(
            String customerEmail,
            Long projectId,
            Long quotationId) {

        Project project = projectService.getOwnedCustomerProject(customerEmail, projectId);
        if (project.getStatus() != ProjectStatus.OPEN
                && project.getStatus() != ProjectStatus.QUOTATIONS_RECEIVED) {
            throw new BadRequestException(
                    "Project already has an accepted architect or is closed. Status: " + project.getStatus()
            );
        }

        Quotation selectedQuotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quotation not found with id: " + quotationId
                ));

        if (!selectedQuotation.getProject().getId().equals(project.getId())) {
            throw new BadRequestException("Quotation does not belong to this project");
        }

        if (selectedQuotation.getStatus() != QuotationStatus.PENDING) {
            throw new BadRequestException(
                    "Only PENDING quotations can be accepted. Current status: "
                            + selectedQuotation.getStatus()
            );
        }

        Architect selectedArchitect = selectedQuotation.getArchitect();
        if (!selectedArchitect.isApproved() || !selectedArchitect.getUser().isActive()) {
            throw new BadRequestException("Selected architect account is not approved and active");
        }

        List<Quotation> allProjectQuotations =
                quotationRepository.findByProjectIdOrderBySubmittedAtDesc(project.getId());

        for (Quotation q : allProjectQuotations) {
            if (q.getId().equals(selectedQuotation.getId())) {
                q.setStatus(QuotationStatus.ACCEPTED);
            } else if (q.getStatus() == QuotationStatus.PENDING) {
                q.setStatus(QuotationStatus.REJECTED);
            }
        }
        quotationRepository.saveAll(allProjectQuotations);

        project.setAssignedArchitect(selectedArchitect);
        project.setAssignedAt(LocalDateTime.now());
        project.setStatus(ProjectStatus.ASSIGNED);
        Project updatedProject = projectRepository.save(project);

        return new QuotationAcceptanceResponse(
                "Quotation accepted and architect assigned successfully",
                ProjectResponse.fromEntity(updatedProject),
                QuotationResponse.fromEntity(selectedQuotation)
        );
    }

    private List<QuotationResponse> fetchSortedProjectQuotations(Long projectId, String sortBy) {
        List<Quotation> list;
        if ("cost".equalsIgnoreCase(sortBy)) {
            list = quotationRepository.findByProjectIdOrderByEstimatedCostAsc(projectId);
        } else if ("duration".equalsIgnoreCase(sortBy)) {
            list = quotationRepository.findByProjectIdOrderByEstimatedDurationDaysAsc(projectId);
        } else {
            list = quotationRepository.findByProjectIdOrderBySubmittedAtDesc(projectId);
        }
        return list.stream().map(QuotationResponse::fromEntity).toList();
    }

    private Quotation getOwnedQuotation(Long architectId, Long quotationId) {
        Quotation quotation = quotationRepository.findById(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Quotation not found with id: " + quotationId
                ));

        if (!quotation.getArchitect().getId().equals(architectId)) {
            throw new ForbiddenOperationException("You do not have access to this quotation");
        }
        return quotation;
    }

    private void applyQuotationFields(Quotation quotation, QuotationRequest request) {
        quotation.setEstimatedCost(request.getEstimatedCost());
        quotation.setEstimatedCompletionDuration(request.getEstimatedCompletionDuration().trim());
        quotation.setEstimatedDurationDays(request.getEstimatedDurationDays());
        quotation.setDescription(request.getDescription().trim());
        quotation.setProposedDesignDetails(request.getProposedDesignDetails().trim());
    }
}

