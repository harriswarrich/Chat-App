package com.example.chatapp.service;

import com.example.chatapp.entity.Message;
import com.example.chatapp.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public Message save(Message message) {
        if (message.getTimestamp() == null) {
            message.setTimestamp(Instant.now());
        }
        return messageRepository.save(message);
    }

    public List<Message> getMessageHistory(String roomId) {
        return messageRepository.findByRoomIdOrderByTimestampAsc(roomId);
    }

    public Page<Message> getMessageHistory(String roomId, Pageable pageable) {
        return messageRepository.findByRoomId(roomId, pageable);
    }

    public Message getMessageById(String messageId) {
        return messageRepository.findById(messageId).orElse(null);
    }
}



