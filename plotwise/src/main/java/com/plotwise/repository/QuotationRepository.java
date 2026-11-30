package com.plotwise.repository;

import com.plotwise.model.Quotation;
import com.plotwise.model.QuotationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

    List<Quotation> findByProjectIdOrderBySubmittedAtDesc(Long projectId);

    List<Quotation> findByProjectIdOrderByEstimatedCostAsc(Long projectId);

    List<Quotation> findByProjectIdOrderByEstimatedDurationDaysAsc(Long projectId);

    List<Quotation> findByArchitectIdOrderBySubmittedAtDesc(Long architectId);

    List<Quotation> findByArchitectIdAndStatusOrderBySubmittedAtDesc(
            Long architectId, QuotationStatus status);

    boolean existsByProjectIdAndArchitectIdAndStatus(
            Long projectId, Long architectId, QuotationStatus status);

    List<Quotation> findByStatusOrderBySubmittedAtDesc(QuotationStatus status);

    long countByStatus(QuotationStatus status);
}

