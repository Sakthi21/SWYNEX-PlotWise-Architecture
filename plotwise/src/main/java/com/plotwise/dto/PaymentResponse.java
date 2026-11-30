package com.plotwise.dto;

import com.plotwise.model.PaymentRecord;
import com.plotwise.model.PaymentStatus;
import com.plotwise.model.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {

    private Long id;
    private Long projectId;
    private String projectTitle;
    private Long customerId;
    private String customerName;
    private Long architectId;
    private String architectName;
    private BigDecimal amount;
    private PaymentType paymentType;
    private PaymentStatus paymentStatus;
    private String transactionReference;
    private String paymentMethod;
    private String remarks;
    private String gatewayProvider;
    private String gatewayOrderId;
    private LocalDateTime paymentDate;
    private LocalDateTime createdAt;

    public static PaymentResponse fromEntity(PaymentRecord record) {
        PaymentResponse response = new PaymentResponse();
        response.id = record.getId();
        response.projectId = record.getProject().getId();
        response.projectTitle = record.getProject().getTitle();
        response.customerId = record.getCustomer().getId();
        response.customerName = record.getCustomer().getFullName();
        response.architectId = record.getArchitect().getId();
        response.architectName = record.getArchitect().getUser().getFullName();
        response.amount = record.getAmount();
        response.paymentType = record.getPaymentType();
        response.paymentStatus = record.getPaymentStatus();
        response.transactionReference = record.getTransactionReference();
        response.paymentMethod = record.getPaymentMethod();
        response.remarks = record.getRemarks();
        response.gatewayProvider = record.getGatewayProvider();
        response.gatewayOrderId = record.getGatewayOrderId();
        response.paymentDate = record.getPaymentDate();
        response.createdAt = record.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Long getArchitectId() {
        return architectId;
    }

    public String getArchitectName() {
        return architectName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getRemarks() {
        return remarks;
    }

    public String getGatewayProvider() {
        return gatewayProvider;
    }

    public String getGatewayOrderId() {
        return gatewayOrderId;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

