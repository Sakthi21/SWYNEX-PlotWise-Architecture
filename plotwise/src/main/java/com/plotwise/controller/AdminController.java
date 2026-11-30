package com.plotwise.controller;

import com.plotwise.dto.*;
import com.plotwise.model.PaymentStatus;
import com.plotwise.model.ProjectStatus;
import com.plotwise.model.QuotationStatus;
import com.plotwise.model.VerificationStatus;
import com.plotwise.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardResponse> getDashboardSummary() {
        return ResponseEntity.ok(adminService.getDashboardSummary());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<UserResponse>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers(
            @RequestParam(required = false) String role) {

        return ResponseEntity.ok(adminService.getAllUsers(role));
    }

    @PatchMapping("/users/{userId}/status")
    public ResponseEntity<UserResponse> updateUserAccountStatus(
            Authentication authentication,
            @PathVariable Long userId,
            @Valid @RequestBody AccountStatusUpdateRequest request) {

        return ResponseEntity.ok(
                adminService.updateUserStatus(authentication.getName(), userId, request)
        );
    }

    @GetMapping("/architects")
    public ResponseEntity<List<ArchitectProfileResponse>> getAllArchitects(
            @RequestParam(required = false) VerificationStatus status) {

        return ResponseEntity.ok(adminService.getAllArchitects(status));
    }

    @PatchMapping("/architects/{architectId}/verify")
    public ResponseEntity<ArchitectProfileResponse> verifyArchitect(
            @PathVariable Long architectId,
            @Valid @RequestBody ArchitectVerificationRequest request) {

        return ResponseEntity.ok(adminService.verifyArchitect(architectId, request));
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            @RequestParam(required = false) ProjectStatus status) {

        return ResponseEntity.ok(adminService.getAllProjects(status));
    }

    @GetMapping("/quotations")
    public ResponseEntity<List<QuotationResponse>> getAllQuotations(
            @RequestParam(required = false) QuotationStatus status) {

        return ResponseEntity.ok(adminService.getAllQuotations(status));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getAllPayments(
            @RequestParam(required = false) PaymentStatus status) {

        return ResponseEntity.ok(adminService.getAllPayments(status));
    }

    @PatchMapping("/payments/{paymentId}/status")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable Long paymentId,
            @Valid @RequestBody PaymentStatusUpdateRequest request) {

        return ResponseEntity.ok(adminService.updatePaymentStatus(paymentId, request));
    }
}

