package com.ebookstore.controller;

import com.ebookstore.dto.AuthResponse;
import com.ebookstore.dto.LoginRequest;
import com.ebookstore.dto.RegisterRequest;
import com.ebookstore.entity.User;
import com.ebookstore.repository.UserRepository;
import com.ebookstore.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired private AuthenticationManager authenticationManager;
    @Autowired private UserRepository        userRepository;
    @Autowired private PasswordEncoder       passwordEncoder;
    @Autowired private JwtUtils              jwtUtils;

    // ── Login ─────────────────────────────────────────────────────────────────

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        // Delegate to Spring Security — validates credentials and throws on failure
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(new AuthResponse(
                jwt,
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole().name()
        ));
    }

    // ── Register ──────────────────────────────────────────────────────────────

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(false, "Username is already taken!"));
        }
        if (userRepository.existsByEmail(req.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(false, "Email is already in use!"));
        }

        User user = new User();
        user.setUsername(req.getUsername());
        user.setEmail(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFirstName(req.getFirstName());
        user.setLastName(req.getLastName());
        user.setPhoneNumber(req.getPhoneNumber());
        user.setAddress(req.getAddress());
        user.setRole(User.Role.USER);
        user.setGiftPoints(0);
        user.setEnabled(true);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse(true, "User registered successfully!"));
    }

    // ── Token validate ────────────────────────────────────────────────────────

    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String token) {
        try {
            String jwt = token.substring(7);
            if (jwtUtils.validateJwtToken(jwt)) {
                String username = jwtUtils.getUserNameFromJwtToken(jwt);
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                return ResponseEntity.ok(new AuthResponse(
                        jwt, user.getId(), user.getUsername(), user.getEmail(), user.getRole().name()));
            }
            return ResponseEntity.status(401).body("Invalid token");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }

    // ── Current user profile ──────────────────────────────────────────────────

    @GetMapping("/me")
    public ResponseEntity<?> getMe(@AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(Map.of(
                "id",          currentUser.getId(),
                "username",    currentUser.getUsername(),
                "email",       currentUser.getEmail(),
                "firstName",   currentUser.getFirstName(),
                "lastName",    currentUser.getLastName(),
                "phoneNumber", currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "",
                "address",     currentUser.getAddress()     != null ? currentUser.getAddress()     : "",
                "role",        currentUser.getRole().name(),
                "giftPoints",  currentUser.getGiftPoints()  != null ? currentUser.getGiftPoints()  : 0
        ));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(
            @AuthenticationPrincipal User currentUser,
            @RequestBody Map<String, String> updates) {

        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updates.containsKey("firstName"))   user.setFirstName(updates.get("firstName"));
        if (updates.containsKey("lastName"))    user.setLastName(updates.get("lastName"));
        if (updates.containsKey("phoneNumber")) user.setPhoneNumber(updates.get("phoneNumber"));
        if (updates.containsKey("address"))     user.setAddress(updates.get("address"));
        if (updates.containsKey("password") && !updates.get("password").isBlank()) {
            user.setPassword(passwordEncoder.encode(updates.get("password")));
        }

        userRepository.save(user);
        return ResponseEntity.ok(new MessageResponse(true, "Profile updated successfully"));
    }

    // ── Gift points balance ───────────────────────────────────────────────────

    @GetMapping("/gift-points")
    public ResponseEntity<?> getGiftPoints(@AuthenticationPrincipal User currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(Map.of("giftPoints", user.getGiftPoints() != null ? user.getGiftPoints() : 0));
    }

    // ── Inner helper ──────────────────────────────────────────────────────────

    static class MessageResponse {
        private boolean success;
        private String  message;

        public MessageResponse(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess()       { return success; }
        public void setSuccess(boolean s){ this.success = s; }
        public String getMessage()       { return message; }
        public void setMessage(String m) { this.message = m; }
    }
}

// Made with Bob
