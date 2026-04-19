package com.matchfinder.service;



import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.Team;
import com.matchfinder.entity.User;
import com.matchfinder.repository.ChallengeRepository;
import com.matchfinder.repository.TeamRepository;
import com.matchfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;
    private final ChallengeRepository challengeRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void banUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBanned(true);
        user.setActive(false);
        userRepository.save(user);
    }

    public void unbanUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setBanned(false);
        user.setActive(true);
        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }

    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    public void deleteTeam(Long teamId) {
        teamRepository.deleteById(teamId);
    }

    public List<Challenge> getAllChallenges() {
        return challengeRepository.findAll();
    }

    public void deleteChallenge(Long challengeId) {
        challengeRepository.deleteById(challengeId);
    }

    public Map<String, Long> getDashboardStats() {
        return Map.of(
                "totalUsers",      userRepository.count(),
                "totalTeams",      teamRepository.count(),
                "totalChallenges", challengeRepository.count(),
                "bannedUsers",     userRepository.countByBannedTrue(),
                "activeTeams",     teamRepository.countByAvailableNowTrue()
        );
    }
}