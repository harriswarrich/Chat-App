package com.example.chatapp.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user_deleted_messages")
@CompoundIndex(name = "user_message_idx", def = "{'userId': 1, 'messageId': 1}", unique = true)
public class UserDeletedMessage {
    @Id
    private String id;
    private String userId;
    private String messageId;
    private Instant deletedAt;
    
    public UserDeletedMessage(String userId, String messageId) {
        this.userId = userId;
        this.messageId = messageId;
        this.deletedAt = Instant.now();
    }
}
