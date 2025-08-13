package com.example.chatapp.controller;

import com.example.chatapp.dto.CreateRoomRequest;
import com.example.chatapp.entity.Message;
import com.example.chatapp.entity.Room;
import com.example.chatapp.service.MessageService;
import com.example.chatapp.service.RoomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
@Slf4j
public class RoomController {

    private final RoomService roomService;
    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @PostMapping
    public ResponseEntity<?> createRoom(@Valid @RequestBody CreateRoomRequest request, Principal principal) {
        try {
            if (principal == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            Room room = roomService.createRoom(request.getName(), principal.getName());
            
            // Broadcast room list update to all connected clients
            broadcastRoomListUpdate();
            
            return ResponseEntity.ok(room);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Failed to create room. Please try again later."));
        }
    }

    @PostMapping("/{roomId}/join")
    public ResponseEntity<?> joinRoom(@PathVariable String roomId, Principal principal) {
        try {
            if (principal == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            Room room = roomService.joinRoom(roomId, principal.getName());
            
            // Broadcast room list update to all connected clients
            broadcastRoomListUpdate();
            
            return ResponseEntity.ok(room);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Failed to join room. Please try again later."));
        }
    }

    @PostMapping("/{roomId}/leave")
    public ResponseEntity<?> leaveRoom(@PathVariable String roomId, Principal principal) {
        try {
            if (principal == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            Room room = roomService.leaveRoom(roomId, principal.getName());
            
            // Broadcast room list update to all connected clients
            broadcastRoomListUpdate();
            
            return ResponseEntity.ok(room);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Failed to leave room. Please try again later."));
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllRooms() {
        try {
            List<Room> rooms = roomService.getAllRooms();
            return ResponseEntity.ok(rooms);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch rooms. Please try again later."));
        }
    }

    @GetMapping("/my-rooms")
    public ResponseEntity<?> getMyRooms(Principal principal) {
        try {
            if (principal == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(createErrorResponse("Authentication required"));
            }

            List<Room> rooms = roomService.getUserRooms(principal.getName());
            return ResponseEntity.ok(rooms);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch user rooms. Please try again later."));
        }
    }

    @GetMapping("/{roomId}")
    public ResponseEntity<?> getRoomById(@PathVariable String roomId) {
        try {
            return roomService.getRoomById(roomId)
                    .<ResponseEntity<?>>map(room -> ResponseEntity.ok(room))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(createErrorResponse("Room not found")));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch room. Please try again later."));
        }
    }

    @GetMapping("/{roomId}/messages")
    public ResponseEntity<?> getRoomMessages(@PathVariable String roomId, Principal principal) {
        try {
            log.debug("Getting messages for room: {} by user: {}", roomId, principal != null ? principal.getName() : "null");
            
            if (principal == null) {
                log.warn("Unauthenticated request for room messages: {}", roomId);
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

            List<Message> messages = messageService.getMessageHistory(roomId);
            log.debug("Retrieved {} messages for room '{}'", messages.size(), roomId);
            return ResponseEntity.ok(messages);

        } catch (Exception e) {
            log.error("Failed to fetch messages for room '{}': {}", roomId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Failed to fetch messages. Please try again later."));
        }
    }

    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }

    private void broadcastRoomListUpdate() {
        try {
            List<Room> allRooms = roomService.getAllRooms();
            log.debug("Broadcasting room list update with {} rooms", allRooms.size());
            messagingTemplate.convertAndSend("/topic/rooms", allRooms);
        } catch (Exception e) {
            log.error("Failed to broadcast room list update", e);
        }
    }
}
