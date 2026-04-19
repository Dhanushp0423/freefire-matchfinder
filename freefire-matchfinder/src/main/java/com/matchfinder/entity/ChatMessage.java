package com.matchfinder.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenge_id")
    @JsonIgnoreProperties({
            "challengerTeam", "challengedTeam",
            "hibernateLazyInitializer", "handler"
    })
    private Challenge challenge;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sender_id")
    @JsonIgnoreProperties({"password", "hibernateLazyInitializer", "handler"})
    private User sender;

    @Column(length = 1000)
    private String content;

    private LocalDateTime sentAt;
    private LocalDateTime expiresAt;

    @PrePersist
    public void prePersist() {
        this.sentAt    = LocalDateTime.now();
        this.expiresAt = this.sentAt.plusHours(24);
    }
}