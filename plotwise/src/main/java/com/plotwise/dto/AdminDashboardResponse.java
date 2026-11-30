package com.plotwise.dto;

public class AdminDashboardResponse {

    private long totalUsers;
    private long totalCustomers;
    private long totalArchitects;
    private long pendingArchitectVerifications;
    private long approvedArchitects;
    private long totalProjects;
    private long openProjects;
    private long assignedProjects;
    private long inProgressProjects;
    private long completedProjects;
    private long totalQuotations;
    private long totalPayments;

    public AdminDashboardResponse(
            long totalUsers, long totalCustomers, long totalArchitects,
            long pendingArchitectVerifications, long approvedArchitects,
            long totalProjects, long openProjects, long assignedProjects,
            long inProgressProjects, long completedProjects,
            long totalQuotations, long totalPayments) {
        this.totalUsers = totalUsers;
        this.totalCustomers = totalCustomers;
        this.totalArchitects = totalArchitects;
        this.pendingArchitectVerifications = pendingArchitectVerifications;
        this.approvedArchitects = approvedArchitects;
        this.totalProjects = totalProjects;
        this.openProjects = openProjects;
        this.assignedProjects = assignedProjects;
        this.inProgressProjects = inProgressProjects;
        this.completedProjects = completedProjects;
        this.totalQuotations = totalQuotations;
        this.totalPayments = totalPayments;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public long getTotalArchitects() {
        return totalArchitects;
    }

    public long getPendingArchitectVerifications() {
        return pendingArchitectVerifications;
    }

    public long getApprovedArchitects() {
        return approvedArchitects;
    }

    public long getTotalProjects() {
        return totalProjects;
    }

    public long getOpenProjects() {
        return openProjects;
    }

    public long getAssignedProjects() {
        return assignedProjects;
    }

    public long getInProgressProjects() {
        return inProgressProjects;
    }

    public long getCompletedProjects() {
        return completedProjects;
    }

    public long getTotalQuotations() {
        return totalQuotations;
    }

    public long getTotalPayments() {
        return totalPayments;
    }
}

