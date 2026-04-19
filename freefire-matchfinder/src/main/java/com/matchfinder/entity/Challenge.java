package com.matchfinder.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "challenges")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Challenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenger_team_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team challengerTeam;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenged_team_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team challengedTeam;

    @Enumerated(EnumType.STRING)
    private ChallengeStatus status;

    private LocalDateTime sentAt;
    private LocalDateTime respondedAt;

    @PrePersist
    public void prePersist() {
        this.sentAt = LocalDateTime.now();
    }

    public enum ChallengeStatus { PENDING, ACCEPTED, REJECTED, COMPLETED }
}