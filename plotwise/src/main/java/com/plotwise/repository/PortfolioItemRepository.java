package com.plotwise.repository;

import com.plotwise.model.PortfolioItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PortfolioItemRepository extends JpaRepository<PortfolioItem, Long> {

    List<PortfolioItem> findByArchitectIdOrderByCreatedAtDesc(Long architectId);

    Optional<PortfolioItem> findByIdAndArchitectId(Long id, Long architectId);
}

