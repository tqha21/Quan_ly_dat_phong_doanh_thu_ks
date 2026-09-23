package com.example.hotel.controller;

import com.example.hotel.entity.ChatMessage;
import com.example.hotel.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageRepository chatMessageRepository;

    @MessageMapping("/chat.sendMessage")
    public void processMessage(@Payload ChatMessage chatMessage) {
        // Save message to database
        ChatMessage savedMsg = chatMessageRepository.save(chatMessage);
        
        // If the sender is NOT admin, we send to the specific admin (or all admins). 
        // For simplicity, we broadcast to a general /topic/admin-messages for admins to listen
        // AND we send to the specific user's queue so the user receives it.
        
        if (!"ADMIN".equals(chatMessage.getSenderId())) {
            // Customer sent a message. Notify admins.
            messagingTemplate.convertAndSend("/topic/admin-messages", savedMsg);
            // Also send back to user so their UI can update if they have multiple tabs open (optional)
            messagingTemplate.convertAndSendToUser(chatMessage.getCustomerId(), "/queue/messages", savedMsg);
        } else {
            // Admin sent a message. Notify the specific customer.
            messagingTemplate.convertAndSendToUser(chatMessage.getCustomerId(), "/queue/messages", savedMsg);
        }
    }

    @GetMapping("/api/chat/history/{customerId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String customerId) {
        List<ChatMessage> history = chatMessageRepository.findByCustomerIdOrderByTimestampAsc(customerId);
        return ResponseEntity.ok(history);
    }
}
