package com.plotwise.service;

import com.plotwise.dto.PaymentRequest;
import com.plotwise.dto.PaymentResponse;
import com.plotwise.dto.PaymentStatusUpdateRequest;
import com.plotwise.exception.BadRequestException;
import com.plotwise.exception.DuplicateResourceException;
import com.plotwise.exception.ForbiddenOperationException;
import com.plotwise.exception.ResourceNotFoundException;
import com.plotwise.model.*;
import com.plotwise.repository.PaymentRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRecordRepository paymentRecordRepository;
    private final ProjectService projectService;
    private final UserService userService;
    private final ArchitectService architectService;

    public PaymentService(
            PaymentRecordRepository paymentRecordRepository,
            ProjectService projectService,
            UserService userService,
            ArchitectService architectService) {

        this.paymentRecordRepository = paymentRecordRepository;
        this.projectService = projectService;
        this.userService = userService;
        this.architectService = architectService;
    }

    @Transactional
    public PaymentResponse recordCustomerPayment(
            String customerEmail,
            Long projectId,
            PaymentRequest request) {

        Project project = projectService.getOwnedCustomerProject(customerEmail, projectId);
        if (project.getAssignedArchitect() == null) {
            throw new BadRequestException(
                    "Cannot record payment before an architect is selected and assigned to this project"
            );
        }
        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BadRequestException("Cannot record payment for a cancelled project");
        }

        String txRef = request.getTransactionReference().trim();
        if (paymentRecordRepository.existsByTransactionReference(txRef)) {
            throw new DuplicateResourceException(
                    "Payment with transaction reference already exists: " + txRef
            );
        }

        PaymentRecord record = new PaymentRecord();
        record.setProject(project);
        record.setCustomer(project.getCustomer());
        record.setArchitect(project.getAssignedArchitect());
        record.setAmount(request.getAmount());
        record.setPaymentType(request.getPaymentType());
        // Recorded manually or pending gateway verification; never fakes a live gateway charge
        record.setPaymentStatus(
                request.getGatewayOrderId() != null && !request.getGatewayOrderId().isBlank()
                        ? PaymentStatus.PENDING
                        : PaymentStatus.RECORDED
        );
        record.setTransactionReference(txRef);
        record.setPaymentMethod(request.getPaymentMethod());
        record.setRemarks(request.getRemarks());
        record.setGatewayProvider(request.getGatewayProvider());
        record.setGatewayOrderId(request.getGatewayOrderId());
        record.setPaymentDate(
                request.getPaymentDate() != null ? request.getPaymentDate() : LocalDateTime.now()
        );

        return PaymentResponse.fromEntity(paymentRecordRepository.save(record));
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerProjectPayments(String customerEmail, Long projectId) {
        projectService.getOwnedCustomerProject(customerEmail, projectId);
        return paymentRecordRepository.findByProjectIdOrderByPaymentDateDesc(projectId)
                .stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getCustomerPayments(String customerEmail) {
        User customer = userService.getActiveUserByEmail(customerEmail);
        return paymentRecordRepository.findByCustomerIdOrderByPaymentDateDesc(customer.getId())
                .stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getArchitectPayments(String architectEmail) {
        Architect architect = architectService.getArchitectByEmail(architectEmail);
        return paymentRecordRepository.findByArchitectIdOrderByPaymentDateDesc(architect.getId())
                .stream()
                .map(PaymentResponse::fromEntity)
                .toList();
    }

    @Transactional
    public PaymentResponse updatePaymentStatusByArchitect(
            String architectEmail,
            Long paymentId,
            PaymentStatusUpdateRequest request) {

        Architect architect = architectService.getArchitectByEmail(architectEmail);
        PaymentRecord record = paymentRecordRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment record not found with id: " + paymentId
                ));

        if (!record.getArchitect().getId().equals(architect.getId())) {
            throw new ForbiddenOperationException("You do not have access to this payment record");
        }

        record.setPaymentStatus(request.getPaymentStatus());
        if (request.getRemarks() != null && !request.getRemarks().isBlank()) {
            record.setRemarks(request.getRemarks().trim());
        }

        return PaymentResponse.fromEntity(paymentRecordRepository.save(record));
    }
}

