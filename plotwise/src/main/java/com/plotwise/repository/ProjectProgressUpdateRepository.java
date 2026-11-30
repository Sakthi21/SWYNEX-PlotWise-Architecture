package com.plotwise.repository;

import com.plotwise.model.ProjectProgressUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectProgressUpdateRepository extends JpaRepository<ProjectProgressUpdate, Long> {

    List<ProjectProgressUpdate> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}

