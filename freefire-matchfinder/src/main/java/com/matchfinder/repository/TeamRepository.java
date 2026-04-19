package com.matchfinder.repository;



import com.matchfinder.entity.District;
import com.matchfinder.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByDistrict(District district);
    List<Team> findByAvailableNowTrue();
    List<Team> findByTeamNameContainingIgnoreCase(String name);
    List<Team> findByDistrictAndAvailableNowTrue(District district);
    boolean existsByTeamName(String teamName);
    long countByAvailableNowTrue();

    // Leaderboard queries — sorted by wins
    List<Team> findAllByOrderByWonMatchesDescTotalMatchesDesc();
    List<Team> findByDistrictOrderByWonMatchesDescTotalMatchesDesc(District district);
}