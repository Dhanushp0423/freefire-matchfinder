package com.matchfinder.dto;

import com.matchfinder.entity.District;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeamDto {

    // ── Request DTO (create / update team) ────────────────

    @NotBlank(message = "Team name is required")
    @Size(min = 3, max = 50, message = "Team name must be 3–50 characters")
    private String teamName;

    @Size(max = 255, message = "Description too long")
    private String description;

    @NotNull(message = "District is required")
    private District district;

    private boolean availableNow;

    // Player UIDs to add when creating team (optional at creation)
    private List<PlayerDto> players;

    // ── Response DTO (what frontend receives) ─────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Long id;
        private String teamName;
        private String description;
        private District district;
        private boolean availableNow;
        private String captainUsername;
        private List<PlayerDto.Response> players;
        private String createdAt;
    }
}
