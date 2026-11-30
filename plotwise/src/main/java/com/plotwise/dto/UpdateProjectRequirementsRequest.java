package com.plotwise.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class UpdateProjectRequirementsRequest {

    @NotBlank(message = "Project title is required")
    private String title;

    @NotNull(message = "Budget is required")
    @DecimalMin(value = "1.0", message = "Budget must be positive")
    private BigDecimal budget;

    @NotNull(message = "Required floors is required")
    @Min(value = 1, message = "At least 1 floor is required")
    private Integer requiredFloors;

    @NotNull(message = "Number of bedrooms is required")
    @Min(value = 0, message = "Number of bedrooms cannot be negative")
    private Integer numberOfBedrooms;

    private String preferredArchitecturalStyle;

    private String additionalRequirements;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public Integer getRequiredFloors() {
        return requiredFloors;
    }

    public void setRequiredFloors(Integer requiredFloors) {
        this.requiredFloors = requiredFloors;
    }

    public Integer getNumberOfBedrooms() {
        return numberOfBedrooms;
    }

    public void setNumberOfBedrooms(Integer numberOfBedrooms) {
        this.numberOfBedrooms = numberOfBedrooms;
    }

    public String getPreferredArchitecturalStyle() {
        return preferredArchitecturalStyle;
    }

    public void setPreferredArchitecturalStyle(String preferredArchitecturalStyle) {
        this.preferredArchitecturalStyle = preferredArchitecturalStyle;
    }

    public String getAdditionalRequirements() {
        return additionalRequirements;
    }

    public void setAdditionalRequirements(String additionalRequirements) {
        this.additionalRequirements = additionalRequirements;
    }
}

