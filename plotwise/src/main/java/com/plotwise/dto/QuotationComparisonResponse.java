package com.plotwise.dto;

import java.math.BigDecimal;
import java.util.List;

public class QuotationComparisonResponse {

    private Long projectId;
    private String projectTitle;
    private BigDecimal projectBudget;
    private int totalQuotations;
    private BigDecimal lowestCost;
    private BigDecimal highestCost;
    private Integer shortestDurationDays;
    private List<QuotationResponse> quotations;

    public QuotationComparisonResponse(
            Long projectId,
            String projectTitle,
            BigDecimal projectBudget,
            int totalQuotations,
            BigDecimal lowestCost,
            BigDecimal highestCost,
            Integer shortestDurationDays,
            List<QuotationResponse> quotations) {
        this.projectId = projectId;
        this.projectTitle = projectTitle;
        this.projectBudget = projectBudget;
        this.totalQuotations = totalQuotations;
        this.lowestCost = lowestCost;
        this.highestCost = highestCost;
        this.shortestDurationDays = shortestDurationDays;
        this.quotations = quotations;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public BigDecimal getProjectBudget() {
        return projectBudget;
    }

    public int getTotalQuotations() {
        return totalQuotations;
    }

    public BigDecimal getLowestCost() {
        return lowestCost;
    }

    public BigDecimal getHighestCost() {
        return highestCost;
    }

    public Integer getShortestDurationDays() {
        return shortestDurationDays;
    }

    public List<QuotationResponse> getQuotations() {
        return quotations;
    }
}

