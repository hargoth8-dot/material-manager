package com.club.material.messaging.repository;

import com.club.material.messaging.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByRecipientIdAndDeletedByRecipientFalse(Long recipientId);

    List<Message> findBySenderIdAndDeletedBySenderFalse(Long senderId);
}
