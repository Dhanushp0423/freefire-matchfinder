package com.matchfinder.repository;

import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChallengeRepository extends JpaRepository<Challenge, Long> {

    // Challenges received by a team (they are challenged)
    List<Challenge> findByChallengedTeam(Team team);

    // Challenges sent by a team (they are the challenger)
    List<Challenge> findByChallengerTeam(Team team);

    // Pending challenges received by a team
    List<Challenge> findByChallengedTeamAndStatus(Team team, Challenge.ChallengeStatus status);

    // Check for existing pending challenge between two teams
    Optional<Challenge> findByChallengerTeamAndChallengedTeamAndStatus(
            Team challenger,
            Team challenged,
            Challenge.ChallengeStatus status
    );
}