package com.matchfinder.repository;



import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.District;
import com.matchfinder.entity.MatchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchResultRepository extends JpaRepository<MatchResult, Long> {

    Optional<MatchResult> findByChallenge(Challenge challenge);

    Optional<MatchResult> findByChallengeId(Long challengeId);

    List<MatchResult> findByStatus(MatchResult.ResultStatus status);

    // Leaderboard: all confirmed results, team win counts
    @Query("""
        SELECT t.id, t.teamName, t.district, t.wonMatches, t.lostMatches, t.totalMatches
        FROM Team t
        WHERE t.totalMatches > 0
        ORDER BY t.wonMatches DESC, t.totalMatches DESC
        """)
    List<Object[]> findLeaderboard();

    // District leaderboard
    @Query("""
        SELECT t.id, t.teamName, t.district, t.wonMatches, t.lostMatches, t.totalMatches
        FROM Team t
        WHERE t.district = :district AND t.totalMatches > 0
        ORDER BY t.wonMatches DESC, t.totalMatches DESC
        """)
    List<Object[]> findLeaderboardByDistrict(@Param("district") District district);
}