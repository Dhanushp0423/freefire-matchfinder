package com.matchfinder.repository;

import com.matchfinder.entity.Player;
import com.matchfinder.entity.Team;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findByTeam(Team team);

    long countByTeam(Team team);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM players WHERE id = :playerId", nativeQuery = true)
    void deleteByIdNative(@Param("playerId") Long playerId);

    @Query(value = "SELECT * FROM players WHERE team_id = :teamId", nativeQuery = true)
    List<Player> findByTeamIdNative(@Param("teamId") Long teamId);

    @Transactional
    void deleteByTeam(Team team);
}