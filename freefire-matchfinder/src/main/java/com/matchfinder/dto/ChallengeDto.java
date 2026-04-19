package com.matchfinder.dto;

import com.matchfinder.entity.Challenge;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChallengeDto {

    // ── Request ────────────────────────────────────────────

    private Long challengerTeamId;
    private Long challengedTeamId;

    // ── Response ───────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String challengerTeamName;
        private String challengedTeamName;


        private Challenge.ChallengeStatus status;


        private String sentAt;
        private String respondedAt;
        private boolean chatEnabled;
    }
}