package com.plotwise.dto;

public class QuotationAcceptanceResponse {

    private String message;
    private ProjectResponse project;
    private QuotationResponse acceptedQuotation;

    public QuotationAcceptanceResponse(
            String message,
            ProjectResponse project,
            QuotationResponse acceptedQuotation) {
        this.message = message;
        this.project = project;
        this.acceptedQuotation = acceptedQuotation;
    }

    public String getMessage() {
        return message;
    }

    public ProjectResponse getProject() {
        return project;
    }

    public QuotationResponse getAcceptedQuotation() {
        return acceptedQuotation;
    }
}

