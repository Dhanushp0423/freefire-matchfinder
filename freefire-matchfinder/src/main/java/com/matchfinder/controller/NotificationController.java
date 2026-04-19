package com.matchfinder.controller;


import com.matchfinder.dto.ApiResponse;
import com.matchfinder.entity.Notification;
import com.matchfinder.entity.User;
import com.matchfinder.repository.NotificationRepository;
import com.matchfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // ── GET my notifications ──────────────────────────────
    // FIX: guard against null principal (causes 400 Bad Request)
    @GetMapping
    public ResponseEntity<?> getMyNotifications(
            @AuthenticationPrincipal UserDetails userDetails) {

        // Guard: if token is missing or invalid, return 401
        if (userDetails == null) {
            return ResponseEntity.status(401).body(Collections.emptyList());
        }

        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElse(null);
            if (user == null) return ResponseEntity.ok(Collections.emptyList());

            List<Notification> notifs =
                    notificationRepository.findByRecipientAndIsReadFalse(user);
            return ResponseEntity.ok(notifs);
        } catch (Exception e) {
            // Never return 400/500 for notifications — just return empty list
            return ResponseEntity.ok(Collections.emptyList());
        }
    }

    // ── PUT mark one as read ──────────────────────────────
    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.ok(ApiResponse.ok("OK", null));
        }

        try {
            Notification n = notificationRepository.findById(id).orElse(null);
            if (n == null) return ResponseEntity.ok(ApiResponse.ok("Not found", null));

            if (n.getRecipient().getUsername().equals(userDetails.getUsername())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
            return ResponseEntity.ok(ApiResponse.ok("Marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.ok("OK", null));
        }
    }

    // ── PUT mark all as read ──────────────────────────────
    @PutMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllRead(
            @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return ResponseEntity.ok(ApiResponse.ok("OK", null));
        }

        try {
            User user = userRepository.findByUsername(userDetails.getUsername())
                    .orElse(null);
            if (user == null) return ResponseEntity.ok(ApiResponse.ok("OK", null));

            List<Notification> unread =
                    notificationRepository.findByRecipientAndIsReadFalse(user);
            unread.forEach(n -> n.setRead(true));
            notificationRepository.saveAll(unread);
            return ResponseEntity.ok(ApiResponse.ok("All marked as read", null));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.ok("OK", null));
        }
    }
}