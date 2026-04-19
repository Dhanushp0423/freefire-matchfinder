package com.matchfinder.controller;

import com.matchfinder.dto.ApiResponse;
import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.District;
import com.matchfinder.entity.MatchResult;
import com.matchfinder.entity.Team;
import com.matchfinder.repository.TeamRepository;
import com.matchfinder.service.MatchResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchResultController {

    private final MatchResultService matchResultService;
    private final TeamRepository teamRepository;

    // ── POST report who won ────────────────────────────────
    // Called by each captain: "We won" or "They won"
    @PostMapping("/{challengeId}/report")
    public ResponseEntity<?> report(
            @PathVariable Long challengeId,
            @RequestParam Long winnerTeamId,
            @AuthenticationPrincipal UserDetails user) {
        try {
            // Find the reporting captain's team
            Team myTeam = teamRepository.findAll().stream()
                    .filter(t -> t.getCaptain() != null
                            && t.getCaptain().getUsername().equals(user.getUsername()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("You don't have a team"));

            MatchResult result = matchResultService.reportResult(
                    challengeId, myTeam.getId(), winnerTeamId);
            return ResponseEntity.ok(ApiResponse.ok("Report submitted", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ── GET result for a challenge ─────────────────────────
    @GetMapping("/{challengeId}/result")
    public ResponseEntity<?> getResult(@PathVariable Long challengeId) {
        return matchResultService.getResult(challengeId)
                .<ResponseEntity<?>>map(r -> ResponseEntity.ok(ApiResponse.ok("Result", r)))
                .orElseGet(() -> ResponseEntity.ok(
                        ApiResponse.ok("No result yet", null)));
    }

    // ── GET TN-wide leaderboard ────────────────────────────
    @GetMapping("/leaderboard")
    public ResponseEntity<List<Map<String, Object>>> leaderboard() {
        return ResponseEntity.ok(matchResultService.getLeaderboard());
    }

    // ── GET district leaderboard ───────────────────────────
    @GetMapping("/leaderboard/{district}")
    public ResponseEntity<?> leaderboardByDistrict(
            @PathVariable String district) {
        try {
            District d = District.valueOf(district.toUpperCase().trim());
            return ResponseEntity.ok(matchResultService.getLeaderboardByDistrict(d));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid district: " + district));
        }
    }

    // ── PUT admin resolve dispute ──────────────────────────
    @PutMapping("/admin/resolve/{resultId}")
    public ResponseEntity<?> adminResolve(
            @PathVariable Long resultId,
            @RequestParam Long winnerTeamId) {
        try {
            return ResponseEntity.ok(ApiResponse.ok("Resolved",
                    matchResultService.adminResolve(resultId, winnerTeamId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ── PUT play again — creates a new rematch challenge ──
    // Called from dashboard "Play Again" button
    @PutMapping("/{challengeId}/play-again")
    public ResponseEntity<?> playAgain(@PathVariable Long challengeId) {
        try {
            Challenge rematch =
                    matchResultService.requestPlayAgain(challengeId);
            return ResponseEntity.ok(
                    ApiResponse.ok("Rematch challenge sent!", rematch));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ── PUT complete match — marks challenge as COMPLETED ─
    // Called from dashboard "Mark Complete" button
    @PutMapping("/{challengeId}/complete")
    public ResponseEntity<?> completeMatch(@PathVariable Long challengeId) {
        try {
            matchResultService.completeMatch(challengeId);
            return ResponseEntity.ok(ApiResponse.ok("Match marked complete. GG! 🏆", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}