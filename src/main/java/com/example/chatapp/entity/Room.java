package com.example.chatapp.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "rooms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    
    @Id
    private String id;
    
    @NotBlank(message = "Room name is required")
    @Size(min = 1, max = 100, message = "Room name must be between 1 and 100 characters")
    private String name;
    
    @DBRef
    private List<User> members = new ArrayList<>();
    
    private String createdBy; // User ID who created the room
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    public void addMember(User user) {
        // Check if user is already a member by comparing IDs
        boolean alreadyMember = members.stream()
                .anyMatch(member -> member.getId().equals(user.getId()));
        
        if (!alreadyMember) {
            members.add(user);
            onUpdate();
        }
    }
    
    public void removeMember(User user) {
        // Remove member by comparing IDs
        boolean removed = members.removeIf(member -> member.getId().equals(user.getId()));
        if (removed) {
            onUpdate();
        }
    }
}
