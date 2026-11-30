package com.plotwise.service;

import com.plotwise.dto.*;
import com.plotwise.exception.BadRequestException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.*;
import com.plotwise.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final ArchitectRepository architectRepository;
    private final ProjectRepository projectRepository;
    private final QuotationRepository quotationRepository;
    private final PaymentRecordRepository paymentRecordRepository;
    private final ArchitectService architectService;

    public AdminService(
            UserRepository userRepository,
            ArchitectRepository architectRepository,
            ProjectRepository projectRepository,
            QuotationRepository quotationRepository,
            PaymentRecordRepository paymentRecordRepository,
            ArchitectService architectService) {

        this.userRepository = userRepository;
        this.architectRepository = architectRepository;
        this.projectRepository = projectRepository;
        this.quotationRepository = quotationRepository;
        this.paymentRecordRepository = paymentRecordRepository;
        this.architectService = architectService;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboardSummary() {
        return new AdminDashboardResponse(
                userRepository.count(),
                userRepository.countByRole("CUSTOMER"),
                architectRepository.count(),
                architectRepository.countByVerificationStatus(VerificationStatus.PENDING),
                architectRepository.countByVerificationStatus(VerificationStatus.APPROVED),
                projectRepository.count(),
                projectRepository.countByStatus(ProjectStatus.OPEN),
                projectRepository.countByStatus(ProjectStatus.ASSIGNED),
                projectRepository.countByStatus(ProjectStatus.IN_PROGRESS),
                projectRepository.countByStatus(ProjectStatus.COMPLETED),
                quotationRepository.count(),
                paymentRecordRepository.count()
        );
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllCustomers() {
        return userRepository.findByRoleOrderByCreatedAtDesc("CUSTOMER")
                .stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(String role) {
        List<User> users = (role != null && !role.isBlank())
                ? userRepository.findByRoleOrderByCreatedAtDesc(role.trim().toUpperCase())
                : userRepository.findAll();

        return users.stream()
                .map(UserResponse::fromEntity)
                .toList();
    }

    @Transactional
    public UserResponse updateUserStatus(
            String adminEmail,
            Long userId,
            AccountStatusUpdateRequest request) {

        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (targetUser.getEmail().equalsIgnoreCase(UserService.normalizeEmail(adminEmail))
                && request.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Admin cannot suspend or deactivate their own account");
        }

        targetUser.setAccountStatus(request.getAccountStatus());
        return UserResponse.fromEntity(userRepository.save(targetUser));
    }

    @Transactional(readOnly = true)
    public List<ArchitectProfileResponse> getAllArchitects(VerificationStatus status) {
        List<Architect> architects = (status != null)
                ? architectRepository.findByVerificationStatusOrderByCreatedAtDesc(status)
                : architectRepository.findAll();

        return architects.stream()
                .map(architectService::toProfileResponse)
                .toList();
    }

    @Transactional
    public ArchitectProfileResponse verifyArchitect(
            Long architectId,
            ArchitectVerificationRequest request) {

        if (request.getStatus() != VerificationStatus.APPROVED
                && request.getStatus() != VerificationStatus.REJECTED) {
            throw new BadRequestException("Verification status must be APPROVED or REJECTED");
        }

        Architect architect = architectService.getArchitectById(architectId);
        architect.setVerificationStatus(request.getStatus());
        architect.setVerificationRemarks(request.getRemarks());
        architect.setVerifiedAt(LocalDateTime.now());

        Architect saved = architectRepository.save(architect);
        return architectService.toProfileResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects(ProjectStatus status) {
        List<Project> projects = (status != null)
                ? projectRepository.findByStatusOrderByCreatedAtDesc(status)
                : projectRepository.findAll();

        return projects.stream()
                .map(ProjectResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuotationResponse> getAllQuotations(QuotationStatus status) {
        List<Quotation> quotations = (status != null)
                ? quotationRepository.findByStatusOrderBySubmittedAtDesc(status)
                : quotationRepository.findAll();

        return quotations.stream()
                .map(QuotationResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments(PaymentStatus status) {
        List<PaymentRecord> payments = (status != null)
                ? paymentRecordRepository.findByPaymentStatusOrderByPaymentDateDesc(status)
                : paymentRecordRepository.findAll();

        return payments.stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional
    public PaymentResponse updatePaymentStatus(
            Long paymentId,
            PaymentStatusUpdateRequest request) {

        PaymentRecord record = paymentRecordRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment record not found with id: " + paymentId
                ));

        record.setPaymentStatus(request.getPaymentStatus());
        if (request.getRemarks() != null && !request.getRemarks().isBlank()) {
            record.setRemarks(request.getRemarks().trim());
        }

        return PaymentResponse.fromEntity(paymentRecordRepository.save(record));
    }
}

