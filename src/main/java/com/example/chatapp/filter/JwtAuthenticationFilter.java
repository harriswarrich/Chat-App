package com.example.chatapp.filter;

import com.example.chatapp.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;
        
        log.debug("Processing request: {} {}", request.getMethod(), request.getRequestURI());
        log.debug("Authorization header: {}", authHeader != null ? "Present" : "Missing");

        if (authHeader != null) {
            log.debug("Full Authorization header: [{}]", authHeader);
            log.debug("Header length: {}", authHeader.length());
            log.debug("Starts with 'Bearer ': {}", authHeader.startsWith("Bearer "));
        }

        // Check if Authorization header is present and starts with "Bearer "
        if (authHeader == null || !authHeader.trim().toLowerCase().startsWith("bearer ")) {
            log.debug("No valid Authorization header, continuing filter chain");
            filterChain.doFilter(request, response);
            return;
        }
        
        // Extract JWT token - handle both "Bearer " and "bearer "
        String prefix = authHeader.trim().substring(0, 7); // "Bearer " or "bearer "
        jwt = authHeader.trim().substring(7);
        log.debug("Extracted JWT token: {}...", jwt.substring(0, Math.min(jwt.length(), 20)));
        
        try {
            username = jwtUtil.extractUsername(jwt);
            log.debug("Extracted username from token: {}", username);
            
            // If username is extracted and no authentication is set in SecurityContext
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                log.debug("Loaded user details for: {}", username);
                
                // Validate token
                if (jwtUtil.validateToken(jwt, userDetails.getUsername())) {
                    log.debug("Token is valid for user: {}", username);
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                        );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("Set authentication in SecurityContext for user: {}", username);
                } else {
                    log.debug("Token validation failed for user: {}", username);
                }
            }
        } catch (Exception e) {
            log.error("Cannot set user authentication: {}", e.getMessage(), e);
        }
        
        filterChain.doFilter(request, response);
    }
}
