package com.club.material.messaging.controller;

import com.club.material.messaging.dto.MessageDto;
import com.club.material.messaging.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    // 🔹 Récupère directement le userId injecté dans SecurityContext par JwtAuthFilter
    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<MessageDto> sendMessage(@RequestBody MessageDto dto) {
        Long senderId = getCurrentUserId();
        return ResponseEntity.ok(messageService.sendMessage(senderId, dto));
    }

    @GetMapping("/inbox")
    public ResponseEntity<List<MessageDto>> getInbox() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(messageService.getInbox(userId));
    }

    @GetMapping("/outbox")
    public ResponseEntity<List<MessageDto>> getOutbox() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(messageService.getOutbox(userId));
    }

    @PatchMapping("/{messageId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long messageId) {
        Long userId = getCurrentUserId();
        messageService.markAsRead(userId, messageId);
        return ResponseEntity.noContent().build();
    }
}
