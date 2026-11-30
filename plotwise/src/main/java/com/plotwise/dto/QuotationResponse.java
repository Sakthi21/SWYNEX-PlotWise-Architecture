package com.plotwise.dto;

import com.plotwise.model.Quotation;
import com.plotwise.model.QuotationStatus;
import com.plotwise.model.VerificationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class QuotationResponse {

    private Long id;
    private Long projectId;
    private String projectTitle;
    private Long architectId;
    private String architectName;
    private String architectSpecialization;
    private int architectExperienceYears;
    private VerificationStatus architectVerificationStatus;
    private BigDecimal estimatedCost;
    private String estimatedCompletionDuration;
    private Integer estimatedDurationDays;
    private String description;
    private String proposedDesignDetails;
    private QuotationStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime updatedAt;

    public static QuotationResponse fromEntity(Quotation quotation) {
        QuotationResponse response = new QuotationResponse();
        response.id = quotation.getId();
        response.projectId = quotation.getProject().getId();
        response.projectTitle = quotation.getProject().getTitle();
        response.architectId = quotation.getArchitect().getId();
        response.architectName = quotation.getArchitect().getUser().getFullName();
        response.architectSpecialization = quotation.getArchitect().getSpecialization();
        response.architectExperienceYears = quotation.getArchitect().getExperienceYears();
        response.architectVerificationStatus = quotation.getArchitect().getVerificationStatus();
        response.estimatedCost = quotation.getEstimatedCost();
        response.estimatedCompletionDuration = quotation.getEstimatedCompletionDuration();
        response.estimatedDurationDays = quotation.getEstimatedDurationDays();
        response.description = quotation.getDescription();
        response.proposedDesignDetails = quotation.getProposedDesignDetails();
        response.status = quotation.getStatus();
        response.submittedAt = quotation.getSubmittedAt();
        response.updatedAt = quotation.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public Long getArchitectId() {
        return architectId;
    }

    public String getArchitectName() {
        return architectName;
    }

    public String getArchitectSpecialization() {
        return architectSpecialization;
    }

    public int getArchitectExperienceYears() {
        return architectExperienceYears;
    }

    public VerificationStatus getArchitectVerificationStatus() {
        return architectVerificationStatus;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public String getEstimatedCompletionDuration() {
        return estimatedCompletionDuration;
    }

    public Integer getEstimatedDurationDays() {
        return estimatedDurationDays;
    }

    public String getDescription() {
        return description;
    }

    public String getProposedDesignDetails() {
        return proposedDesignDetails;
    }

    public QuotationStatus getStatus() {
        return status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

