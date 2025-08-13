package com.example.chatapp.controller;

import com.example.chatapp.entity.Message;
import com.example.chatapp.entity.User;
import com.example.chatapp.service.MessageService;
import com.example.chatapp.service.RoomService;
import com.example.chatapp.service.UserDeletedMessageService;
import com.example.chatapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
@Slf4j
public class MessageController {

    private final MessageService messageService;
    private final RoomService roomService;
    private final UserDeletedMessageService userDeletedMessageService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getMessages(
            @RequestParam String roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            Principal principal) {
        
        try {
            log.debug("Getting messages for room: {} by user: {} (page: {}, size: {})", 
                     roomId, principal != null ? principal.getName() : "null", page, size);
            
            if (principal == null) {
                log.warn("Unauthenticated request for messages in room: {}", roomId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            String username = principal.getName();
            log.debug("Checking if user '{}' is member of room '{}'", username, roomId);
            
            // Validate user is in the room
            boolean isUserInRoom = roomService.isUserInRoom(roomId, username);
            log.debug("User '{}' in room '{}': {}", username, roomId, isUserInRoom);
            
            if (!isUserInRoom) {
                log.warn("User '{}' attempted to access messages for room '{}' they're not a member of", username, roomId);
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(createErrorResponse("Access denied: You are not a member of this room"));
            }

            // Create pageable with sorting
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            Sort sort = Sort.by(direction, sortBy);
            Pageable pageable = PageRequest.of(page, size, sort);

            Page<Message> messagePage = messageService.getMessageHistory(roomId, pageable);
            log.debug("Retrieved {} messages for room '{}' (page {}/{})", 
                     messagePage.getContent().size(), roomId, page + 1, messagePage.getTotalPages());
            
            // Get user ID for filtering deleted messages
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));
            
            // Filter out messages that this user has deleted
            List<String> messageIds = messagePage.getContent().stream()
                    .map(Message::getId)
                    .collect(Collectors.toList());
            
            Set<String> deletedMessageIds = userDeletedMessageService.getDeletedMessageIdsForUser(user.getId(), messageIds);
            
            List<Message> filteredMessages = messagePage.getContent().stream()
                    .filter(message -> !deletedMessageIds.contains(message.getId()))
                    .collect(Collectors.toList());
            
            log.debug("Filtered {} messages for user '{}' (removed {} deleted messages)", 
                     filteredMessages.size(), username, messagePage.getContent().size() - filteredMessages.size());
            
            // Create response with pagination metadata
            Map<String, Object> response = new HashMap<>();
            response.put("content", filteredMessages);
            response.put("page", messagePage.getNumber());
            response.put("size", messagePage.getSize());
            response.put("totalElements", messagePage.getTotalElements()); // Note: This is the total before filtering
            response.put("totalPages", messagePage.getTotalPages());
            response.put("first", messagePage.isFirst());
            response.put("last", messagePage.isLast());
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to fetch messages for room '{}': {}", roomId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch messages. Please try again later."));
        }
    }

    @DeleteMapping("/{messageId}/hide")
    public ResponseEntity<?> hideMessageForUser(@PathVariable String messageId, Principal principal) {
        try {
            log.debug("Hiding message {} for user {}", messageId, principal != null ? principal.getName() : "null");
            
            if (principal == null) {
                log.warn("Unauthenticated request to hide message: {}", messageId);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            String username = principal.getName();
            
            // Get user ID
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));
            
            // Verify the message exists
            Message message = messageService.getMessageById(messageId);
            if (message == null) {
                log.warn("User '{}' attempted to hide non-existent message: {}", username, messageId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("Message not found"));
            }
            
            // Verify user is in the room where the message was sent
            if (!roomService.isUserInRoom(message.getRoomId(), username)) {
                log.warn("User '{}' attempted to hide message from room '{}' they're not a member of", username, message.getRoomId());
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(createErrorResponse("Access denied: You are not a member of this room"));
            }
            
            // Mark message as deleted for this user
            userDeletedMessageService.markMessageAsDeletedForUser(user.getId(), messageId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Message hidden successfully");
            response.put("messageId", messageId);
            
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to hide message '{}' for user '{}': {}", messageId, 
                     principal != null ? principal.getName() : "null", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to hide message. Please try again later."));
        }
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}
