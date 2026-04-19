

package com.matchfinder.dto;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChatMessageDto {
    private Long   challengeId;
    private String content;
}