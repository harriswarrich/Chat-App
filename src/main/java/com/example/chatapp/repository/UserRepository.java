package com.example.chatapp.repository;

import com.example.chatapp.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    // Case-insensitive queries for duplicate checking
    @Query(value = "{'username': {$regex: ?0, $options: 'i'}}", exists = true)
    boolean existsByUsernameIgnoreCase(String username);
    
    // Email is already normalized to lowercase, but adding for completeness
    @Query(value = "{'email': {$regex: ?0, $options: 'i'}}", exists = true)
    boolean existsByEmailIgnoreCase(String email);
}
