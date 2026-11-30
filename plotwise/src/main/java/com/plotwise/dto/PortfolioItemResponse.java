package com.plotwise.dto;

import com.plotwise.model.PortfolioItem;

import java.time.LocalDateTime;

public class PortfolioItemResponse {

    private Long id;
    private String title;
    private String description;
    private String architecturalStyle;
    private String projectLocation;
    private String projectUrl;
    private String imageUrl;
    private Integer completionYear;
    private LocalDateTime createdAt;

    public PortfolioItemResponse(Long id, String title, String description,
                                 String architecturalStyle, String projectLocation,
                                 String projectUrl, String imageUrl,
                                 Integer completionYear, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.architecturalStyle = architecturalStyle;
        this.projectLocation = projectLocation;
        this.projectUrl = projectUrl;
        this.imageUrl = imageUrl;
        this.completionYear = completionYear;
        this.createdAt = createdAt;
    }

    public static PortfolioItemResponse fromEntity(PortfolioItem item) {
        return new PortfolioItemResponse(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getArchitecturalStyle(),
                item.getProjectLocation(),
                item.getProjectUrl(),
                item.getImageUrl(),
                item.getCompletionYear(),
                item.getCreatedAt()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getArchitecturalStyle() {
        return architecturalStyle;
    }

    public String getProjectLocation() {
        return projectLocation;
    }

    public String getProjectUrl() {
        return projectUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Integer getCompletionYear() {
        return completionYear;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

