package com.example.chatapp.controller;

import com.example.chatapp.dto.AuthResponse;
import com.example.chatapp.dto.ErrorResponse;
import com.example.chatapp.dto.LoginRequest;
import com.example.chatapp.dto.RegisterRequest;
import com.example.chatapp.entity.User;
import com.example.chatapp.repository.UserRepository;
import com.example.chatapp.service.UserValidationService;
import com.example.chatapp.util.ErrorResponseUtil;
import com.example.chatapp.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {
    
    private final UserRepository userRepository;
    private final UserValidationService userValidationService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {

            
            // Comprehensive validation using the validation service
            UserValidationService.ValidationResult validation = userValidationService.validateNewUser(
                request.getUsername(), 
                request.getEmail(), 
                request.getPassword()
            );
            
            if (!validation.isValid()) {
                log.warn("Registration validation failed for username '{}': {}", 
                        request.getUsername(), validation.getErrors());
                return ErrorResponseUtil.badRequest(validation.getFirstError());
            }
            
            // Create new user with normalized data
            User user = new User();
            user.setUsername(userValidationService.normalizeUsername(request.getUsername()));
            user.setEmail(userValidationService.normalizeEmail(request.getEmail()));
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            user.onCreate();
            
            userRepository.save(user);
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername());
            
            log.info("User '{}' registered successfully", user.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getEmail()));
            
        } catch (Exception e) {
            log.error("Registration failed for username '{}': {}", request.getUsername(), e.getMessage(), e);
            return ErrorResponseUtil.internalServerError("Registration failed. Please try again later.");
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {

            
            // Validate login credentials
            UserValidationService.ValidationResult validation = userValidationService.validateLoginCredentials(
                request.getUsername(), 
                request.getPassword()
            );
            
            if (!validation.isValid()) {
                log.warn("Login validation failed for username '{}': {}", 
                        request.getUsername(), validation.getErrors());
                return ErrorResponseUtil.badRequest(validation.getFirstError());
            }
            
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    userValidationService.normalizeUsername(request.getUsername()), 
                    request.getPassword()
                )
            );
            
            // Get user details
            User user = userRepository.findByUsername(userValidationService.normalizeUsername(request.getUsername()))
                    .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getUsername());
            
            log.info("User '{}' logged in successfully", user.getUsername());
            return ResponseEntity.ok(new AuthResponse(token, user.getUsername(), user.getEmail()));
            
        } catch (AuthenticationException e) {
            log.warn("Login failed for username '{}': Invalid credentials", request.getUsername());
            return ErrorResponseUtil.unauthorized("Invalid username or password");
        } catch (Exception e) {
            log.error("Login failed for username '{}': {}", request.getUsername(), e.getMessage(), e);
            return ErrorResponseUtil.internalServerError("Login failed. Please try again later.");
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> testProtectedEndpoint() {
        return ResponseEntity.ok("This is a protected endpoint! Authentication successful.");
    }
}
