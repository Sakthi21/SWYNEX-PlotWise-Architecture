package com.plotwise.repository;

import com.plotwise.model.PaymentRecord;
import com.plotwise.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    List<PaymentRecord> findByProjectIdOrderByPaymentDateDesc(Long projectId);

    List<PaymentRecord> findByCustomerIdOrderByPaymentDateDesc(Long customerId);

    List<PaymentRecord> findByArchitectIdOrderByPaymentDateDesc(Long architectId);

    List<PaymentRecord> findByPaymentStatusOrderByPaymentDateDesc(PaymentStatus paymentStatus);

    boolean existsByTransactionReference(String transactionReference);

    long countByPaymentStatus(PaymentStatus paymentStatus);
}

