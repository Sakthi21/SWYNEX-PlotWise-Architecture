package com.plotwise.dto;

import com.plotwise.model.FacingDirection;
import com.plotwise.model.LandType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class UpdateLandDetailsRequest {

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be >= -90")
    @DecimalMax(value = "90.0", message = "Latitude must be <= 90")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be >= -180")
    @DecimalMax(value = "180.0", message = "Longitude must be <= 180")
    private Double longitude;

    private String locationAddress;

    @NotNull(message = "Land area is required")
    @DecimalMin(value = "1.0", message = "Land area must be positive")
    private Double landArea;

    @NotNull(message = "Land length is required")
    @DecimalMin(value = "1.0", message = "Land length must be positive")
    private Double landLength;

    @NotNull(message = "Land width is required")
    @DecimalMin(value = "1.0", message = "Land width must be positive")
    private Double landWidth;

    private String landDimensions;

    @NotNull(message = "Land type is required")
    private LandType landType;

    @NotNull(message = "Facing direction is required")
    private FacingDirection facingDirection;

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public Double getLandArea() {
        return landArea;
    }

    public void setLandArea(Double landArea) {
        this.landArea = landArea;
    }

    public Double getLandLength() {
        return landLength;
    }

    public void setLandLength(Double landLength) {
        this.landLength = landLength;
    }

    public Double getLandWidth() {
        return landWidth;
    }

    public void setLandWidth(Double landWidth) {
        this.landWidth = landWidth;
    }

    public String getLandDimensions() {
        return landDimensions;
    }

    public void setLandDimensions(String landDimensions) {
        this.landDimensions = landDimensions;
    }

    public LandType getLandType() {
        return landType;
    }

    public void setLandType(LandType landType) {
        this.landType = landType;
    }

    public FacingDirection getFacingDirection() {
        return facingDirection;
    }

    public void setFacingDirection(FacingDirection facingDirection) {
        this.facingDirection = facingDirection;
    }
}

