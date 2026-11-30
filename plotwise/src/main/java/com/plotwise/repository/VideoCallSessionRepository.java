package com.plotwise.repository;

import com.plotwise.model.VideoCallSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VideoCallSessionRepository extends JpaRepository<VideoCallSession, Long> {

    List<VideoCallSession> findByProjectIdOrderByScheduledAtDesc(Long projectId);
}

