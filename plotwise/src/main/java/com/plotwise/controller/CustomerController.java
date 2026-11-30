package com.plotwise.controller;

import com.plotwise.dto.*;
import com.plotwise.service.PaymentService;
import com.plotwise.service.ProjectProgressService;
import com.plotwise.service.ProjectService;
import com.plotwise.service.QuotationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final ProjectService projectService;
    private final QuotationService quotationService;
    private final PaymentService paymentService;
    private final ProjectProgressService progressService;

    public CustomerController(
            ProjectService projectService,
            QuotationService quotationService,
            PaymentService paymentService,
            ProjectProgressService progressService) {

        this.projectService = projectService;
        this.quotationService = quotationService;
        this.paymentService = paymentService;
        this.progressService = progressService;
    }

    // Customer dashboard
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getCustomerDashboard(
            Authentication authentication) {

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to PlotWise Customer Dashboard!");
        response.put("email", authentication.getName());
        response.put("role", "CUSTOMER");
        return ResponseEntity.ok(response);
    }

    // Project & Land Details Management
    @PostMapping("/projects")
    public ResponseEntity<ProjectResponse> createProject(
            Authentication authentication,
            @Valid @RequestBody CreateProjectRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(projectService.createProject(authentication.getName(), request));
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getMyProjects(
            Authentication authentication) {

        return ResponseEntity.ok(projectService.getCustomerProjects(authentication.getName()));
    }

    @GetMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponse> getMyProjectById(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectService.getCustomerProjectById(authentication.getName(), projectId)
        );
    }

    @PutMapping("/projects/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody CreateProjectRequest request) {

        return ResponseEntity.ok(
                projectService.updateProject(authentication.getName(), projectId, request)
        );
    }

    @PatchMapping("/projects/{projectId}/land-details")
    public ResponseEntity<ProjectResponse> updateLandDetails(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateLandDetailsRequest request) {

        return ResponseEntity.ok(
                projectService.updateLandDetails(authentication.getName(), projectId, request)
        );
    }

    @PatchMapping("/projects/{projectId}/requirements")
    public ResponseEntity<ProjectResponse> updateProjectRequirements(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequirementsRequest request) {

        return ResponseEntity.ok(
                projectService.updateRequirements(authentication.getName(), projectId, request)
        );
    }

    @PatchMapping("/projects/{projectId}/cancel")
    public ResponseEntity<ProjectResponse> cancelProject(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                projectService.cancelProject(authentication.getName(), projectId)
        );
    }

    @DeleteMapping("/projects/{projectId}")
    public ResponseEntity<ApiMessageResponse> deleteProject(
            Authentication authentication,
            @PathVariable Long projectId) {

        projectService.deleteProject(authentication.getName(), projectId);
        return ResponseEntity.ok(new ApiMessageResponse("Project deleted successfully"));
    }

    // Quotation Review, Comparison & Architect Selection
    @GetMapping("/projects/{projectId}/quotations")
    public ResponseEntity<List<QuotationResponse>> getProjectQuotations(
            Authentication authentication,
            @PathVariable Long projectId,
            @RequestParam(required = false) String sortBy) {

        return ResponseEntity.ok(
                quotationService.getCustomerProjectQuotations(
                        authentication.getName(), projectId, sortBy)
        );
    }

    @GetMapping("/projects/{projectId}/quotations/compare")
    public ResponseEntity<QuotationComparisonResponse> compareProjectQuotations(
            Authentication authentication,
            @PathVariable Long projectId,
            @RequestParam(required = false, defaultValue = "cost") String sortBy) {

        return ResponseEntity.ok(
                quotationService.compareQuotations(
                        authentication.getName(), projectId, sortBy)
        );
    }

    @PostMapping("/projects/{projectId}/quotations/{quotationId}/accept")
    public ResponseEntity<QuotationAcceptanceResponse> acceptQuotation(
            Authentication authentication,
            @PathVariable Long projectId,
            @PathVariable Long quotationId) {

        return ResponseEntity.ok(
                quotationService.acceptQuotation(
                        authentication.getName(), projectId, quotationId)
        );
    }

    // Payments
    @PostMapping("/projects/{projectId}/payments")
    public ResponseEntity<PaymentResponse> recordPayment(
            Authentication authentication,
            @PathVariable Long projectId,
            @Valid @RequestBody PaymentRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paymentService.recordCustomerPayment(
                        authentication.getName(), projectId, request));
    }

    @GetMapping("/projects/{projectId}/payments")
    public ResponseEntity<List<PaymentResponse>> getProjectPayments(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                paymentService.getCustomerProjectPayments(authentication.getName(), projectId)
        );
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getAllMyPayments(
            Authentication authentication) {

        return ResponseEntity.ok(paymentService.getCustomerPayments(authentication.getName()));
    }

    // Progress Tracking
    @GetMapping("/projects/{projectId}/progress")
    public ResponseEntity<ProjectProgressOverviewResponse> trackProjectProgress(
            Authentication authentication,
            @PathVariable Long projectId) {

        return ResponseEntity.ok(
                progressService.getCustomerProjectProgress(authentication.getName(), projectId)
        );
    }
}
