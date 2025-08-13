package com.example.chatapp.repository;

import com.example.chatapp.entity.Room;
import com.example.chatapp.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends MongoRepository<Room, String> {
    List<Room> findByMembersContaining(User user);
    List<Room> findByCreatedBy(String userId);
    boolean existsByName(String name);
}
