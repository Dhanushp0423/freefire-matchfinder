package com.matchfinder.controller;


import com.matchfinder.dto.ApiResponse;
import com.matchfinder.dto.ChatMessageDto;
import com.matchfinder.entity.ChatMessage;
import com.matchfinder.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // ── REST: Get chat history ────────────────────────────
    @GetMapping("/api/chat/{challengeId}/messages")
    public ResponseEntity<List<ChatMessage>> getMessages(
            @PathVariable Long challengeId) {
        return ResponseEntity.ok(chatService.getMessages(challengeId));
    }

    // ── REST: Send message (HTTP fallback for when WS fails) ─
    @PostMapping("/api/chat/{challengeId}/send")
    public ResponseEntity<?> sendViaRest(
            @PathVariable Long challengeId,
            @RequestBody ChatMessageDto dto,
            @AuthenticationPrincipal UserDetails user) {
        try {
            ChatMessage msg = chatService.sendMessage(
                    challengeId, user.getUsername(), dto.getContent());

            // Also broadcast via WebSocket so the other team sees it in real-time
            messagingTemplate.convertAndSend("/topic/chat/" + challengeId, msg);

            return ResponseEntity.ok(ApiResponse.ok("Message sent", msg));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    // ── WebSocket: Send message via STOMP ─────────────────
    @MessageMapping("/chat/{challengeId}")
    public void sendViaWS(
            @DestinationVariable Long challengeId,
            @Payload String content,
            @Header("username") String username) {
        try {
            ChatMessage msg = chatService.sendMessage(challengeId, username, content);
            messagingTemplate.convertAndSend("/topic/chat/" + challengeId, msg);
        } catch (Exception e) {
            // silent — WS errors are swallowed
        }
    }
}