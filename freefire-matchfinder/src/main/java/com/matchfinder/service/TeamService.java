//package com.matchfinder.com.matchfinder.service;
//
//import com.matchfinder.com.matchfinder.entity.*;
//import com.matchfinder.com.matchfinder.repository.*;
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.PersistenceContext;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//public class TeamService {
//
//    private final TeamRepository   teamRepository;
//    private final UserRepository   userRepository;
//    private final PlayerRepository playerRepository;
//
//    @PersistenceContext
//    private EntityManager entityManager;
//
//    // ── Create team ────────────────────────────────────────
//    @Transactional
//    public Team createTeam(String captainUsername, String teamName,
//                           String description, District district) {
//        User captain = userRepository.findByUsername(captainUsername)
//                .orElseThrow(() -> new RuntimeException("User not found"));
//
//        if (teamRepository.existsByTeamName(teamName)) {
//            throw new RuntimeException(
//                    "A team with this name already exists. Choose another Team Name BRO!!.");
//        }
//
//        Team team = Team.builder()
//                .teamName(teamName)
//                .description(description)
//                .district(district)
//                .captain(captain)
//                .availableNow(false)
//                .build();
//
//        return teamRepository.save(team);
//    }
//
//    // ── Get all teams — refresh each team's player list from DB ──
//    @Transactional(readOnly = true)
//    public List<Team> getAllTeams() {
//        // Clear cache so every fetch is fresh from DB
//        entityManager.clear();
//        List<Team> teams = teamRepository.findAll();
//        // Reload players for every team via native query to bypass cache
//        teams.forEach(t -> t.setPlayers(
//                playerRepository.findByTeamIdNative(t.getId())));
//        return teams;
//    }
//
//    // ── Get single team — fresh from DB ────────────────────
//    @Transactional(readOnly = true)
//    public Team getTeamById(Long id) {
//        entityManager.clear();
//        Team team = teamRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Team not found: " + id));
//        // Fresh player list via native query
//        team.setPlayers(playerRepository.findByTeamIdNative(id));
//        return team;
//    }
//
//    // ── Get by district ────────────────────────────────────
//    @Transactional(readOnly = true)
//    public List<Team> getTeamsByDistrict(District district) {
//        entityManager.clear();
//        List<Team> teams = teamRepository.findByDistrict(district);
//        teams.forEach(t -> t.setPlayers(
//                playerRepository.findByTeamIdNative(t.getId())));
//        return teams;
//    }
//
//    // ── Get available teams ────────────────────────────────
//    @Transactional(readOnly = true)
//    public List<Team> getAvailableTeams() {
//        entityManager.clear();
//        List<Team> teams = teamRepository.findByAvailableNowTrue();
//        teams.forEach(t -> t.setPlayers(
//                playerRepository.findByTeamIdNative(t.getId())));
//        return teams;
//    }
//
//    // ── Search by name ─────────────────────────────────────
//    @Transactional(readOnly = true)
//    public List<Team> searchTeams(String name) {
//        entityManager.clear();
//        List<Team> teams = teamRepository.findByTeamNameContainingIgnoreCase(name);
//        teams.forEach(t -> t.setPlayers(
//                playerRepository.findByTeamIdNative(t.getId())));
//        return teams;
//    }
//
//    // ── Set availability ───────────────────────────────────
//    @Transactional
//    public Team setAvailability(Long teamId, boolean available) {
//        Team team = teamRepository.findById(teamId)
//                .orElseThrow(() -> new RuntimeException("Team not found"));
//        team.setAvailableNow(available);
//        Team saved = teamRepository.save(team);
//        saved.setPlayers(playerRepository.findByTeamIdNative(teamId));
//        return saved;
//    }
//}

package com.matchfinder.service;

import com.matchfinder.entity.*;
import com.matchfinder.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository   teamRepository;
    private final UserRepository   userRepository;
    private final PlayerRepository playerRepository;

    @PersistenceContext
    private EntityManager entityManager;

    // ── Create team ────────────────────────────────────────
    @Transactional
    public Team createTeam(String captainUsername, String teamName,
                           String description, District district) {
        User captain = userRepository.findByUsername(captainUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (teamRepository.existsByTeamName(teamName)) {
            throw new RuntimeException(
                    "A team with this name already exists. Choose another.");
        }

        Team team = Team.builder()
                .teamName(teamName)
                .description(description)
                .district(district)
                .captain(captain)
                .availableNow(false)
                .totalMatches(0)
                .wonMatches(0)
                .lostMatches(0)
                .build();

        return teamRepository.save(team);
    }

    // ── Get all teams — fresh from DB ──────────────────────
    @Transactional(readOnly = true)
    public List<Team> getAllTeams() {
        entityManager.clear();
        List<Team> teams = teamRepository.findAll();
        teams.forEach(t -> t.setPlayers(
                playerRepository.findByTeamIdNative(t.getId())));
        return teams;
    }

    // ── Get single team — fresh from DB ────────────────────
    @Transactional(readOnly = true)
    public Team getTeamById(Long id) {
        entityManager.clear();
        Team team = teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found: " + id));
        team.setPlayers(playerRepository.findByTeamIdNative(id));
        return team;
    }

    // ── Get by district ────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Team> getTeamsByDistrict(District district) {
        entityManager.clear();
        List<Team> teams = teamRepository.findByDistrict(district);
        teams.forEach(t -> t.setPlayers(
                playerRepository.findByTeamIdNative(t.getId())));
        return teams;
    }

    // ── Get available teams ────────────────────────────────
    @Transactional(readOnly = true)
    public List<Team> getAvailableTeams() {
        entityManager.clear();
        List<Team> teams = teamRepository.findByAvailableNowTrue();
        teams.forEach(t -> t.setPlayers(
                playerRepository.findByTeamIdNative(t.getId())));
        return teams;
    }

    // ── Search by name ─────────────────────────────────────
    @Transactional(readOnly = true)
    public List<Team> searchTeams(String name) {
        entityManager.clear();
        List<Team> teams = teamRepository.findByTeamNameContainingIgnoreCase(name);
        teams.forEach(t -> t.setPlayers(
                playerRepository.findByTeamIdNative(t.getId())));
        return teams;
    }

    // ── Set availability ───────────────────────────────────
    // FIX: do NOT call findByTeamIdNative inside a write transaction
    // Just save availability change, let frontend re-render from existing state
    @Transactional
    public Team setAvailability(Long teamId, boolean available) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        team.setAvailableNow(available);
        team.getPlayers().size(); // IMPORTANT 🔥
        teamRepository.save(team);


        // Flush to ensure DB write completes
        teamRepository.flush();
        // Return fresh copy with players loaded
        entityManager.clear();
        Team fresh = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found after save"));
        fresh.setPlayers(playerRepository.findByTeamIdNative(teamId));
        return fresh;
    }
}