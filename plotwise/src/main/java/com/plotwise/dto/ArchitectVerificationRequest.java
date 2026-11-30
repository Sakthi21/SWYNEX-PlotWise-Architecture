package com.plotwise.dto;

import com.plotwise.model.VerificationStatus;
import jakarta.validation.constraints.NotNull;

public class ArchitectVerificationRequest {

    @NotNull(message = "Verification status is required (APPROVED or REJECTED)")
    private VerificationStatus status;

    private String remarks;

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}

