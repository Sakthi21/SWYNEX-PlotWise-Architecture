package com.plotwise.controller;

import com.plotwise.dto.*;
import com.plotwise.model.LandType;
import com.plotwise.model.QuotationStatus;
import com.plotwise.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/architect")
public class ArchitectController {

    private final ArchitectService architectService;
    private final ProjectService projectService;
    private final QuotationService quotationService;
    private final ProjectProgressService progressService;
    private final PaymentService paymentService;

    public ArchitectController(
            ArchitectService architectService,
            ProjectService projectService,
            QuotationService quotationService,
            ProjectProgressService progressService,
            PaymentService paymentService) {

        this.architectService = architectService;
        this.projectService = projectService;
        this.quotationService = quotationService;
        this.progressService = progressService;
        this.paymentService = paymentService;
    }

    // Architect dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getArchitectDashboard(
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to PlotWise Architect Dashboard!");
        response.put("email", authentication.getName());
        response.put("role", "ARCHITECT");
        return ResponseEntity.ok(response);
    }

    // Profile & Portfolio Management
    @GetMapping("/profile")
    public ResponseEntity<ArchitectProfileResponse> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(architectService.getMyProfile(authentication.getName()));
    }

    @PutMapping("/profile")
    public ResponseEntity<ArchitectProfileResponse> updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody ArchitectProfileUpdateRequest request) {

        return ResponseEntity.ok(
                architectService.updateMyProfile(authentication.getName(), request)
        );
    }

    @PostMapping("/portfolio")
    public ResponseEntity<PortfolioItemResponse> addPortfolioItem(
            Authentication authentication,
            @Valid @RequestBody PortfolioItemRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(architectService.addPortfolioItem(authentication.getName(), request));
    }

    @PutMapping("/portfolio/{itemId}")
    public ResponseEntity<PortfolioItemResponse> updatePortfolioItem(
            Authentication authentication,
            @PathVariable Long itemId,
            @Valid @RequestBody PortfolioItemRequest request) {

        return ResponseEntity.ok(
                architectService.updatePortfolioItem(authentication.getName(), itemId, request)
        );
    }

    @DeleteMapping("/portfolio/{itemId}")
    public ResponseEntity<ApiMessageResponse> deletePortfolioItem(
            Authentication authentication,
            @PathVariable Long itemId) {

        architectService.deletePortfolioItem(authentication.getName(), itemId);
        return ResponseEntity.ok(new ApiMessageResponse("Portfolio item deleted successfully"));
    }

    // Project Discovery & Assigned Projects
    @GetMapping("/projects/available")
    public ResponseEntity<List<ProjectResponse>> getAvailableProjects(
            Authentication authentication,
            @RequestParam(required = false) LandType landType,
            @RequestParam(required = false) BigDecimal minBudget,
            @RequestParam(required = false) BigDecimal maxBudget,
            @RequestParam(required = false) String style) {

        return ResponseEntity.ok(
                projectService.getAvailableProjects(
                        authentication.getName(), landType, minBudget, maxBudget, style)
        );
    }

    @GetMapping("/projects/available/{projectId}")
    public ResponseEntity<ProjectResponse> getAvailableProjectDetails(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectService.getAvailableProjectById(authentication.getName(), projectId)
        );
    }

    @GetMapping("/projects/assigned")
    public ResponseEntity<List<ProjectResponse>> getAssignedProjects(
            Authentication authentication) {

        return ResponseEntity.ok(projectService.getAssignedProjects(authentication.getName()));
    }

    @GetMapping("/projects/assigned/{projectId}")
    public ResponseEntity<ProjectResponse> getAssignedProjectDetails(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectService.getAssignedProjectById(authentication.getName(), projectId)
        );
    }

    // Quotation Management
    @PostMapping("/projects/{projectId}/quotations")
    public ResponseEntity<QuotationResponse> submitQuotation(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody QuotationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(quotationService.submitQuotation(
                        authentication.getName(), projectId, request));
    }

    @GetMapping("/quotations")
    public ResponseEntity<List<QuotationResponse>> getMyQuotations(
            Authentication authentication,
            @RequestParam(required = false) QuotationStatus status) {

        return ResponseEntity.ok(
                quotationService.getArchitectQuotations(authentication.getName(), status)
        );
    }

    @PutMapping("/quotations/{quotationId}")
    public ResponseEntity<QuotationResponse> updateQuotation(
            Authentication authentication,
            @PathVariable Long quotationId,
            @Valid @RequestBody QuotationRequest request) {

        return ResponseEntity.ok(
                quotationService.updateQuotation(
                        authentication.getName(), quotationId, request)
        );
    }

    @PatchMapping("/quotations/{quotationId}/withdraw")
    public ResponseEntity<QuotationResponse> withdrawQuotation(
            Authentication authentication,
            @PathVariable Long quotationId) {

        return ResponseEntity.ok(
                quotationService.withdrawQuotation(authentication.getName(), quotationId)
        );
    }

    // Project Progress Updates
    @PostMapping("/projects/{projectId}/progress")
    public ResponseEntity<ProgressUpdateResponse> addProgressUpdate(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody ProgressUpdateRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(progressService.addProgressUpdate(
                        authentication.getName(), projectId, request));
    }

    @GetMapping("/projects/{projectId}/progress")
    public ResponseEntity<ProjectProgressOverviewResponse> getAssignedProjectProgress(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                progressService.getArchitectProjectProgress(authentication.getName(), projectId)
        );
    }

    // Payments
    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getMyProjectPayments(
            Authentication authentication) {

        return ResponseEntity.ok(paymentService.getArchitectPayments(authentication.getName()));
    }

    @PatchMapping("/payments/{paymentId}/status")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            Authentication authentication,
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {

        return ResponseEntity.ok(
                paymentService.updatePaymentStatusByArchitect(
                        authentication.getName(), paymentId, request)
        );
    }
}
