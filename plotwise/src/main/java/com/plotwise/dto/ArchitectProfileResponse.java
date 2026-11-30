package com.plotwise.dto;

import com.plotwise.model.AccountStatus;
import com.plotwise.model.Architect;
import com.plotwise.model.VerificationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class ArchitectProfileResponse {

    private Long architectId;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus accountStatus;
    private int experienceYears;
    private String specialization;
    private String qualification;
    private String portfolioUrl;
    private String bio;
    private String licenseNumber;
    private String city;
    private BigDecimal consultationFee;
    private VerificationStatus verificationStatus;
    private String verificationRemarks;
    private LocalDateTime verifiedAt;
    private LocalDateTime createdAt;
    private List<PortfolioItemResponse> portfolioItems;

    public ArchitectProfileResponse(
            Long architectId, Long userId, String fullName, String email,
            String phone, AccountStatus accountStatus, int experienceYears,
            String specialization, String qualification, String portfolioUrl,
            String bio, String licenseNumber, String city, BigDecimal consultationFee,
            VerificationStatus verificationStatus, String verificationRemarks,
            LocalDateTime verifiedAt, LocalDateTime createdAt,
            List<PortfolioItemResponse> portfolioItems) {
        this.architectId = architectId;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.accountStatus = accountStatus;
        this.experienceYears = experienceYears;
        this.specialization = specialization;
        this.qualification = qualification;
        this.portfolioUrl = portfolioUrl;
        this.bio = bio;
        this.licenseNumber = licenseNumber;
        this.city = city;
        this.consultationFee = consultationFee;
        this.verificationStatus = verificationStatus;
        this.verificationRemarks = verificationRemarks;
        this.verifiedAt = verifiedAt;
        this.createdAt = createdAt;
        this.portfolioItems = portfolioItems;
    }

    public static ArchitectProfileResponse fromEntity(
            Architect architect, List<PortfolioItemResponse> portfolioItems) {
        return new ArchitectProfileResponse(
                architect.getId(),
                architect.getUser().getId(),
                architect.getUser().getFullName(),
                architect.getUser().getEmail(),
                architect.getUser().getPhone(),
                architect.getUser().getAccountStatus(),
                architect.getExperienceYears(),
                architect.getSpecialization(),
                architect.getQualification(),
                architect.getPortfolioUrl(),
                architect.getBio(),
                architect.getLicenseNumber(),
                architect.getCity(),
                architect.getConsultationFee(),
                architect.getVerificationStatus(),
                architect.getVerificationRemarks(),
                architect.getVerifiedAt(),
                architect.getCreatedAt(),
                portfolioItems
        );
    }

    public Long getArchitectId() {
        return architectId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public int getExperienceYears() {
        return experienceYears;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getQualification() {
        return qualification;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public String getBio() {
        return bio;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public String getCity() {
        return city;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public String getVerificationRemarks() {
        return verificationRemarks;
    }

    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<PortfolioItemResponse> getPortfolioItems() {
        return portfolioItems;
    }
}

