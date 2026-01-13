package com.proconnect.proconnect;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatService chatService;

    @MessageMapping("/chat")
    public void processMessage(@Payload ChatMessage chatMessage) {
        chatMessage.setTimestamp(LocalDateTime.now());
        ChatMessage saved = chatService.save(chatMessage);
        
        // Push to recipient's queue (and sender's for confirmation/multi-device)
        // Ideally we use a user-specific queue like /user/{userId}/queue/messages
        // For simplicity, we'll use a public topic that the clients subscribe to and filter
        // Or even better, just dynamic topics based on user IDs
        
        // Sending to recipient
        messagingTemplate.convertAndSendToUser(
                String.valueOf(chatMessage.getRecipientId()), "/queue/messages",
                saved);
                
        // We really should use a user-specific destination. 
        // But ConvertAndSendToUser requires a specific UserPrincipal.
        // Since we are using basic custom auth, let's keep it simple with topics for this demo version:
        
        String topic1 = "/topic/messages/" + chatMessage.getSenderId() + "/" + chatMessage.getRecipientId();
        String topic2 = "/topic/messages/" + chatMessage.getRecipientId() + "/" + chatMessage.getSenderId();

        messagingTemplate.convertAndSend(topic1, saved);
        if (!topic1.equals(topic2)) {
            messagingTemplate.convertAndSend(topic2, saved);
        }

    }

    @GetMapping("/conversations/{userId}")
    public ResponseEntity<List<ConversationDTO>> getConversations(@PathVariable Long userId) {
        return ResponseEntity.ok(chatService.getConversations(userId));
    }

    @GetMapping("/messages/{senderId}/{recipientId}")
    public ResponseEntity<List<ChatMessage>> findChatMessages(@PathVariable Long senderId,
                                                              @PathVariable Long recipientId) {
        return ResponseEntity.ok(chatService.findChatMessages(senderId, recipientId));
    }
}
