package com.matchfinder.controller;


import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.Team;
import com.matchfinder.repository.ChallengeRepository;
import com.matchfinder.repository.TeamRepository;
import com.matchfinder.service.ChallengeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/challenges")
@RequiredArgsConstructor
public class ChallengeController {

    private final ChallengeService challengeService;
    private final ChallengeRepository challengeRepository;
    private final TeamRepository teamRepository;

    // ── POST send challenge ───────────────────────────────
    @PostMapping("/send")
    public ResponseEntity<?> send(
            @RequestParam Long from,
            @RequestParam Long to) {
        try {
            return ResponseEntity.ok(challengeService.sendChallenge(from, to));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── PUT respond to challenge ──────────────────────────
    @PutMapping("/{id}/respond")
    public ResponseEntity<?> respond(
            @PathVariable Long id,
            @RequestParam boolean accept) {
        try {
            return ResponseEntity.ok(
                    challengeService.respondToChallenge(id, accept));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── GET pending (received) challenges for a team ──────
    // FIX: was returning 403 because Security blocked this path
    // Now fixed in SecurityConfig — anyRequest().authenticated() applies
    @GetMapping("/pending/{teamId}")
    public ResponseEntity<?> pending(@PathVariable Long teamId) {
        try {
            return ResponseEntity.ok(
                    challengeService.getPendingChallengesForTeam(teamId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ── GET ALL challenges for team (sent + received) ─────
    // This is the key endpoint that fixes dashboard showing all challenges
    @GetMapping("/team/{teamId}/all")
    public ResponseEntity<?> getAllForTeam(@PathVariable Long teamId) {
        try {
            Team team = teamRepository.findById(teamId)
                    .orElseThrow(() -> new RuntimeException("Team not found"));

            List<Challenge> received =
                    challengeRepository.findByChallengedTeam(team);
            List<Challenge> sent =
                    challengeRepository.findByChallengerTeam(team);

            List<Challenge> all = new ArrayList<>(received);
            all.addAll(sent);
            all.sort((a, b) -> {
                if (a.getSentAt() == null) return 1;
                if (b.getSentAt() == null) return -1;
                return b.getSentAt().compareTo(a.getSentAt());
            });

            return ResponseEntity.ok(all);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}