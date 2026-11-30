package com.plotwise.dto;

import com.plotwise.model.FacingDirection;
import com.plotwise.model.LandType;
import com.plotwise.model.Project;
import com.plotwise.model.ProjectStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProjectResponse {

    private Long id;
    private Long customerId;
    private String customerName;
    private Long assignedArchitectId;
    private String assignedArchitectName;
    private String title;
    private Double latitude;
    private Double longitude;
    private String locationAddress;
    private Double landArea;
    private Double landLength;
    private Double landWidth;
    private String landDimensions;
    private LandType landType;
    private FacingDirection facingDirection;
    private BigDecimal budget;
    private Integer requiredFloors;
    private Integer numberOfBedrooms;
    private String preferredArchitecturalStyle;
    private String additionalRequirements;
    private ProjectStatus status;
    private Integer progressPercentage;
    private String progressNotes;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ProjectResponse fromEntity(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.id = project.getId();
        response.customerId = project.getCustomer().getId();
        response.customerName = project.getCustomer().getFullName();
        if (project.getAssignedArchitect() != null) {
            response.assignedArchitectId = project.getAssignedArchitect().getId();
            response.assignedArchitectName = project.getAssignedArchitect().getUser().getFullName();
        }
        response.title = project.getTitle();
        response.latitude = project.getLatitude();
        response.longitude = project.getLongitude();
        response.locationAddress = project.getLocationAddress();
        response.landArea = project.getLandArea();
        response.landLength = project.getLandLength();
        response.landWidth = project.getLandWidth();
        response.landDimensions = project.getLandDimensions();
        response.landType = project.getLandType();
        response.facingDirection = project.getFacingDirection();
        response.budget = project.getBudget();
        response.requiredFloors = project.getRequiredFloors();
        response.numberOfBedrooms = project.getNumberOfBedrooms();
        response.preferredArchitecturalStyle = project.getPreferredArchitecturalStyle();
        response.additionalRequirements = project.getAdditionalRequirements();
        response.status = project.getStatus();
        response.progressPercentage = project.getProgressPercentage();
        response.progressNotes = project.getProgressNotes();
        response.assignedAt = project.getAssignedAt();
        response.completedAt = project.getCompletedAt();
        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Long getAssignedArchitectId() {
        return assignedArchitectId;
    }

    public String getAssignedArchitectName() {
        return assignedArchitectName;
    }

    public String getTitle() {
        return title;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public Double getLandArea() {
        return landArea;
    }

    public Double getLandLength() {
        return landLength;
    }

    public Double getLandWidth() {
        return landWidth;
    }

    public String getLandDimensions() {
        return landDimensions;
    }

    public LandType getLandType() {
        return landType;
    }

    public FacingDirection getFacingDirection() {
        return facingDirection;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public Integer getRequiredFloors() {
        return requiredFloors;
    }

    public Integer getNumberOfBedrooms() {
        return numberOfBedrooms;
    }

    public String getPreferredArchitecturalStyle() {
        return preferredArchitecturalStyle;
    }

    public String getAdditionalRequirements() {
        return additionalRequirements;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public String getProgressNotes() {
        return progressNotes;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

