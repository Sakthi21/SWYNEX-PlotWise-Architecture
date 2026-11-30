package com.plotwise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class QuotationRequest {

    @NotNull(message = "Estimated cost is required")
    @DecimalMin(value = "1.0", message = "Estimated cost must be positive")
    private BigDecimal estimatedCost;

    @NotBlank(message = "Estimated completion duration label is required")
    private String estimatedCompletionDuration;

    @NotNull(message = "Estimated duration in days is required")
    @Min(value = 1, message = "Estimated duration must be at least 1 day")
    private Integer estimatedDurationDays;

    @NotBlank(message = "Quotation description is required")
    private String description;

    @NotBlank(message = "Proposed design details are required")
    private String proposedDesignDetails;

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public String getEstimatedCompletionDuration() {
        return estimatedCompletionDuration;
    }

    public void setEstimatedCompletionDuration(String estimatedCompletionDuration) {
        this.estimatedCompletionDuration = estimatedCompletionDuration;
    }

    public Integer getEstimatedDurationDays() {
        return estimatedDurationDays;
    }

    public void setEstimatedDurationDays(Integer estimatedDurationDays) {
        this.estimatedDurationDays = estimatedDurationDays;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getProposedDesignDetails() {
        return proposedDesignDetails;
    }

    public void setProposedDesignDetails(String proposedDesignDetails) {
        this.proposedDesignDetails = proposedDesignDetails;
    }
}

