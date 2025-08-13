package com.example.chatapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "messages")
public class Message {
    @Id
    private String id;
    private String roomId;
    private String sender;
    private String recipient;
    private Instant timestamp;
    private String content;
    
    // File attachment fields
    private String fileName;
    private String originalFileName;
    private String fileUrl;
    private String fileType;
    private Long fileSize;
    private MessageType messageType = MessageType.TEXT;
    
    public enum MessageType {
        TEXT, FILE, IMAGE
    }
    
    public boolean hasFile() {
        return fileName != null && !fileName.trim().isEmpty();
    }
    
    public boolean isImageFile() {
        return fileType != null && fileType.startsWith("image/");
    }
}



