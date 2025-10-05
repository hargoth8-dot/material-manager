package com.club.material.messaging.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageDto {
    private Long id;
    private Long senderId;
    private Long recipientId;
    private String subject;
    private String content;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
}
