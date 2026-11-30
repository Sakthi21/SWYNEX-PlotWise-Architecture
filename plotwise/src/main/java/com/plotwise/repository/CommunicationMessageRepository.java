package com.plotwise.repository;

import com.plotwise.model.CommunicationMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommunicationMessageRepository extends JpaRepository<CommunicationMessage, Long> {

    List<CommunicationMessage> findByProjectIdOrderBySentAtAsc(Long projectId);

    List<CommunicationMessage> findByProjectIdAndReceiverIdAndIsReadFalse(
            Long projectId, Long receiverId);
}

