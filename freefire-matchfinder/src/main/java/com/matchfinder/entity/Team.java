//package com.matchfinder.com.matchfinder.entity;
//
//import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
//import jakarta.persistence.*;
//import lombok.*;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//
//@Entity
//@Table(name = "teams")
//@Data @Builder @NoArgsConstructor @AllArgsConstructor
//public class Team {
//
//    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(nullable = false, unique = true)
//    private String teamName;
//    private String description;
//
//    @Enumerated(EnumType.STRING)
//    private District district;
//
//    private boolean availableNow = false;
//    private String logoUrl;
//    private String bannerUrl;
//
//    // ── Win/Loss stats ─────────────────────────────────────
//    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
//    private int totalMatches = 0;
//
//    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
//    private int wonMatches = 0;
//
//    @Column(nullable = false, columnDefinition = "INT DEFAULT 0")
//    private int lostMatches = 0;
//
//    // Calculated: not stored in DB, computed on the fly
//    @Transient
//    public double getWinRate() {
//        if (totalMatches == 0) return 0.0;
//        return Math.round((wonMatches * 100.0 / totalMatches) * 10.0) / 10.0;
//    }
//
//    @ManyToOne(fetch = FetchType.EAGER)
//    @JoinColumn(name = "captain_id")
//    @JsonIgnoreProperties({"password", "hibernateLazyInitializer", "handler"})
//    private User captain;
//
//    @OneToMany(
//            mappedBy = "team",
//            cascade  = {CascadeType.PERSIST, CascadeType.MERGE},
//            orphanRemoval = true,
//            fetch    = FetchType.EAGER
//    )
//    @JsonIgnoreProperties({"team", "user", "hibernateLazyInitializer", "handler"})
//    @Builder.Default
//    private List<Player> players = new ArrayList<>();
//
//    private LocalDateTime createdAt;
//
//    @PrePersist
//    public void prePersist() { this.createdAt = LocalDateTime.now(); }
//}

package com.matchfinder.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "teams")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String teamName;

    private String description;

    @Enumerated(EnumType.STRING)
    private District district;

    // nullable=true so existing rows are not affected by ALTER TABLE
    @Column(name = "available_now", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean availableNow = false;

    // Nullable so Hibernate can ALTER TABLE safely on existing DB
    @Column(name = "logo_url")
    private String logoUrl;

    @Column(name = "banner_url")
    private String bannerUrl;

    // All stats are nullable=true with DB default 0
    // This allows safe ALTER TABLE on existing tables with existing rows
    @Column(name = "total_matches", columnDefinition = "INT DEFAULT 0")
    private Integer totalMatches = 0;

    @Column(name = "won_matches", columnDefinition = "INT DEFAULT 0")
    private Integer wonMatches = 0;

    @Column(name = "lost_matches", columnDefinition = "INT DEFAULT 0")
    private Integer lostMatches = 0;

    // Not stored in DB — calculated on the fly
    @Transient
    public double getWinRate() {
        if (totalMatches == null || totalMatches == 0) return 0.0;
        return Math.round((wonMatches * 100.0 / totalMatches) * 10.0) / 10.0;
    }

    // Safe getters with null protection
    public int getTotalMatchesSafe() { return totalMatches == null ? 0 : totalMatches; }
    public int getWonMatchesSafe()   { return wonMatches   == null ? 0 : wonMatches;   }
    public int getLostMatchesSafe()  { return lostMatches  == null ? 0 : lostMatches;  }

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "captain_id")
    @JsonIgnoreProperties({"password", "hibernateLazyInitializer", "handler"})
    private User captain;

    @OneToMany(
            mappedBy      = "team",
            cascade       = {CascadeType.PERSIST, CascadeType.MERGE},
            orphanRemoval = true,
            fetch         = FetchType.EAGER
    )
    @JsonIgnoreProperties({"team", "user", "hibernateLazyInitializer", "handler"})
    @Builder.Default
    private List<Player> players = new ArrayList<>();

    public void setPlayers(List<Player> players) {
        this.players.clear();
        if (players != null) {
            this.players.addAll(players);
        }
    }

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt    = LocalDateTime.now();
        // Ensure stats are never null on insert
        if (this.totalMatches == null) this.totalMatches = 0;
        if (this.wonMatches   == null) this.wonMatches   = 0;
        if (this.lostMatches  == null) this.lostMatches  = 0;
    }
}