package com.matchfinder.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PlayerDto {

    @NotBlank(message = "Player name is required")
    private String playerName;

    @NotBlank(message = "Free Fire UID is required")
    private String freefireUid;

    private String profileImageUrl;

    public class Response {
        private String message;
        private boolean success;
    }
}
