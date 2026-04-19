package com.matchfinder.controller;



import com.matchfinder.dto.PlayerDto;
import com.matchfinder.entity.Player;
import com.matchfinder.service.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/players")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    // ── GET players for a team ─────────────────────────────
    @GetMapping("/team/{teamId}")
    public ResponseEntity<List<Player>> getPlayers(
            @PathVariable Long teamId) {
        return ResponseEntity.ok(playerService.getPlayersByTeam(teamId));
    }

    // ── POST add player (multipart) ────────────────────────
    @PostMapping(value = "/team/{teamId}/add",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addPlayer(
            @PathVariable Long teamId,
            @RequestPart("player") PlayerDto dto,
            @RequestPart(value = "image", required = false) MultipartFile image,
            @AuthenticationPrincipal UserDetails user) {
        try {
            Player player = playerService.addPlayer(
                    teamId, dto, image, user.getUsername());
            return ResponseEntity.ok(player);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── DELETE remove player ───────────────────────────────
    // FIX: was returning 403 because Security blocked DELETE /api/players/{id}
    // Now handled correctly — authentication is enforced by JWT filter
    @DeleteMapping("/{playerId}")
    public ResponseEntity<?> removePlayer(
            @PathVariable Long playerId,
            @AuthenticationPrincipal UserDetails user) {
        try {
            playerService.removePlayer(playerId, user.getUsername());
            return ResponseEntity.ok("Player removed successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}