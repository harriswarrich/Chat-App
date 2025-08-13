package com.example.chatapp.repository;

import com.example.chatapp.entity.UserDeletedMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDeletedMessageRepository extends MongoRepository<UserDeletedMessage, String> {
    List<UserDeletedMessage> findByUserId(String userId);
    List<UserDeletedMessage> findByUserIdAndMessageIdIn(String userId, List<String> messageIds);
    Optional<UserDeletedMessage> findByUserIdAndMessageId(String userId, String messageId);
    boolean existsByUserIdAndMessageId(String userId, String messageId);
}
