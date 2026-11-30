package com.plotwise.repository;

import com.plotwise.model.Architect;
import com.plotwise.model.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ArchitectRepository extends JpaRepository<Architect, Long> {

    Optional<Architect> findByUserId(Long userId);

    Optional<Architect> findByUserEmail(String email);

    boolean existsByUserId(Long userId);

    List<Architect> findByVerificationStatusOrderByCreatedAtDesc(VerificationStatus verificationStatus);

    long countByVerificationStatus(VerificationStatus verificationStatus);
}
