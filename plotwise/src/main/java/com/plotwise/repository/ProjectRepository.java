package com.plotwise.repository;

import com.plotwise.model.Project;
import com.plotwise.model.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    List<Project> findByAssignedArchitectIdOrderByUpdatedAtDesc(Long architectId);

    List<Project> findByStatusInOrderByCreatedAtDesc(List<ProjectStatus> statuses);

    List<Project> findByStatusOrderByCreatedAtDesc(ProjectStatus status);

    long countByStatus(ProjectStatus status);
}

