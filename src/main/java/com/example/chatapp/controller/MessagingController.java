package com.example.chatapp.controller;

import com.example.chatapp.entity.Message;
import com.example.chatapp.service.MessageService;
import com.example.chatapp.service.RoomService;
import com.example.chatapp.dto.TypingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import java.security.Principal;

@Controller
@RequiredArgsConstructor
@Slf4j
public class MessagingController {

    private final MessageService messageService;
    private final RoomService roomService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload Message message, Principal principal) {
        log.info("Received chat message payload: {}", message);
        
        if (principal == null) {
            log.warn("Unauthenticated user attempted to send message");
            return;
        }
        
        String username = principal.getName();
        String roomId = message.getRoomId();
        
        log.info("Checking if user '{}' is member of room '{}'", username, roomId);
        
        // Validate user is in the room
        if (!roomService.isUserInRoom(roomId, username)) {
            log.warn("User '{}' attempted to send message to room '{}' they're not a member of", username, roomId);
            return;
        }
        
        log.info("User '{}' is authorized to send message to room '{}'", username, roomId);
        
        // Set sender from authenticated principal
        message.setSender(username);
        
        Message saved = messageService.save(message);
        log.info("Message saved successfully. Broadcasting to /topic/messages/{}", roomId);
        messagingTemplate.convertAndSend("/topic/messages/" + roomId, saved);
        log.info("Message broadcast completed for room '{}'", roomId);
    }

    @MessageMapping("/chat.typing")
    public void typing(@Payload TypingEvent typingEvent, Principal principal) {
        log.debug("Received typing event: {} (principal={})", typingEvent, principal != null ? principal.getName() : null);
        
        if (typingEvent == null || typingEvent.getRoomId() == null || principal == null) {
            return;
        }
        
        String username = principal.getName();
        String roomId = typingEvent.getRoomId();
        
        // Validate user is in the room
        if (!roomService.isUserInRoom(roomId, username)) {
            log.warn("User '{}' attempted to send typing event to room '{}' they're not a member of", username, roomId);
            return;
        }
        
        // Set username from authenticated principal
        typingEvent.setUsername(username);
        
        log.debug("Broadcasting typing event to /topic/typing/{}", roomId);
        messagingTemplate.convertAndSend("/topic/typing/" + roomId, typingEvent);
    }
}
