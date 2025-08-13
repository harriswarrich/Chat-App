package com.example.chatapp.service;

import com.example.chatapp.entity.UserDeletedMessage;
import com.example.chatapp.repository.UserDeletedMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDeletedMessageService {

    private final UserDeletedMessageRepository userDeletedMessageRepository;

    public void markMessageAsDeletedForUser(String userId, String messageId) {
        // Check if already marked as deleted
        if (userDeletedMessageRepository.existsByUserIdAndMessageId(userId, messageId)) {
            log.debug("Message {} already marked as deleted for user {}", messageId, userId);
            return;
        }

        UserDeletedMessage deletedMessage = new UserDeletedMessage(userId, messageId);
        userDeletedMessageRepository.save(deletedMessage);
        log.info("Marked message {} as deleted for user {}", messageId, userId);
    }

    public Set<String> getDeletedMessageIdsForUser(String userId) {
        List<UserDeletedMessage> deletedMessages = userDeletedMessageRepository.findByUserId(userId);
        return deletedMessages.stream()
                .map(UserDeletedMessage::getMessageId)
                .collect(Collectors.toSet());
    }

    public Set<String> getDeletedMessageIdsForUser(String userId, List<String> messageIds) {
        List<UserDeletedMessage> deletedMessages = userDeletedMessageRepository.findByUserIdAndMessageIdIn(userId, messageIds);
        return deletedMessages.stream()
                .map(UserDeletedMessage::getMessageId)
                .collect(Collectors.toSet());
    }

    public boolean isMessageDeletedForUser(String userId, String messageId) {
        return userDeletedMessageRepository.existsByUserIdAndMessageId(userId, messageId);
    }
}
