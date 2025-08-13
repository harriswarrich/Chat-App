package com.example.chatapp.service;

import com.example.chatapp.entity.Room;
import com.example.chatapp.entity.User;
import com.example.chatapp.repository.RoomRepository;
import com.example.chatapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {

    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public Room createRoom(String name, String createdByUsername) {
        if (roomRepository.existsByName(name)) {
            throw new RuntimeException("Room with name '" + name + "' already exists");
        }

        User creator = userRepository.findByUsername(createdByUsername)
                .orElseThrow(() -> new RuntimeException("User not found: " + createdByUsername));

        Room room = new Room();
        room.setName(name);
        room.setCreatedBy(creator.getId());
        room.onCreate();
        room.addMember(creator);

        Room saved = roomRepository.save(room);
        log.info("Created room '{}' by user '{}'", name, createdByUsername);
        return saved;
    }

    public Room joinRoom(String roomId, String username) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        room.addMember(user);
        Room saved = roomRepository.save(room);
        log.info("User '{}' joined room '{}'", username, room.getName());
        return saved;
    }

    public Room leaveRoom(String roomId, String username) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found: " + roomId));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        room.removeMember(user);
        Room saved = roomRepository.save(room);
        log.info("User '{}' left room '{}'", username, room.getName());
        return saved;
    }

    public List<Room> getUserRooms(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));
        return roomRepository.findByMembersContaining(user);
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Optional<Room> getRoomById(String roomId) {
        return roomRepository.findById(roomId);
    }

    public boolean isUserInRoom(String roomId, String username) {
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) {
            log.debug("Room not found: {}", roomId);
            return false;
        }

        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            log.debug("User not found: {}", username);
            return false;
        }

        Room room = roomOpt.get();
        User user = userOpt.get();
        
        // Compare by ID instead of object equality
        boolean isMember = room.getMembers().stream()
                .anyMatch(member -> member.getId().equals(user.getId()));
        
        log.debug("User '{}' membership in room '{}': {}", username, room.getName(), isMember);
        return isMember;
    }
}
