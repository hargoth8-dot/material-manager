package com.club.material.messaging.service;

import com.club.material.messaging.dto.MessageDto;
import com.club.material.messaging.model.Message;
import com.club.material.messaging.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageDto sendMessage(Long senderId, MessageDto dto) {
        Message message = Message.builder()
                .senderId(senderId)
                .recipientId(dto.getRecipientId())
                .subject(dto.getSubject())
                .content(dto.getContent())
                .sentAt(LocalDateTime.now())
                .build();

        return toDto(messageRepository.save(message));
    }

    public List<MessageDto> getInbox(Long userId) {
        return messageRepository.findByRecipientIdAndDeletedByRecipientFalse(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<MessageDto> getOutbox(Long userId) {
        return messageRepository.findBySenderIdAndDeletedBySenderFalse(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public void markAsRead(Long userId, Long messageId) {
        messageRepository.findById(messageId).ifPresent(msg -> {
            if (msg.getRecipientId().equals(userId)) {
                msg.setReadAt(LocalDateTime.now());
                messageRepository.save(msg);
            }
        });
    }

    private MessageDto toDto(Message msg) {
        MessageDto dto = new MessageDto();
        dto.setId(msg.getId());
        dto.setSenderId(msg.getSenderId());
        dto.setRecipientId(msg.getRecipientId());
        dto.setSubject(msg.getSubject());
        dto.setContent(msg.getContent());
        dto.setSentAt(msg.getSentAt());
        dto.setReadAt(msg.getReadAt());
        return dto;
    }
}
