package com.matchfinder.entity;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "match_results")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MatchResult {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The challenge this result belongs to
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenge_id")
    @JsonIgnoreProperties({"challengerTeam", "challengedTeam", "hibernateLazyInitializer", "handler"})
    private Challenge challenge;

    // Which team won (null until confirmed)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "winner_team_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team winnerTeam;

    // Which team lost (null until confirmed)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "loser_team_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team loserTeam;

    // What challenger team captain reported
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenger_reported_winner_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team challengerReportedWinner;

    // What challenged team captain reported
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "challenged_reported_winner_id")
    @JsonIgnoreProperties({"players", "hibernateLazyInitializer", "handler"})
    private Team challengedReportedWinner;

    @Enumerated(EnumType.STRING)
    private ResultStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;

    @PrePersist
    public void prePersist() { this.createdAt = LocalDateTime.now(); }

    public enum ResultStatus {
        PENDING,    // waiting for both teams to report
        CONFIRMED,  // both teams agreed — winner/loser recorded
        DISPUTED,   // teams reported different winners — admin reviews
        ADMIN_RESOLVED // admin manually set the winner
    }
}