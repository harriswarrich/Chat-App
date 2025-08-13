package com.example.chatapp.controller;

import com.example.chatapp.dto.TypingEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
@Slf4j
public class DebugController {

    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping("/typing")
    public String broadcastTyping(@RequestBody TypingEvent typingEvent) {
        log.info("Debug: Broadcasting typing event: {}", typingEvent);
        messagingTemplate.convertAndSend("/topic/typing/" + typingEvent.getRoomId(), typingEvent);
        return "Broadcasted typing event to /topic/typing/" + typingEvent.getRoomId();
    }
}
