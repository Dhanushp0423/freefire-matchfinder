package com.matchfinder.service;


import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.Team;
import com.matchfinder.repository.ChallengeRepository;
import com.matchfinder.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChallengeService {

    private final ChallengeRepository challengeRepository;
    private final TeamRepository teamRepository;
    private final NotificationService notificationService;

    // ── Send challenge ─────────────────────────────────────
    public Challenge sendChallenge(Long challengerTeamId, Long challengedTeamId) {
        Team challenger = teamRepository.findById(challengerTeamId)
                .orElseThrow(() -> new RuntimeException("Your team not found"));
        Team challenged = teamRepository.findById(challengedTeamId)
                .orElseThrow(() -> new RuntimeException("Target team not found"));

        if (challengerTeamId.equals(challengedTeamId)) {
            throw new RuntimeException("You cannot challenge your own team");
        }

        // Prevent duplicate pending challenge
        challengeRepository.findByChallengerTeamAndChallengedTeamAndStatus(
                        challenger, challenged, Challenge.ChallengeStatus.PENDING)
                .ifPresent(c -> { throw new RuntimeException("You already have a pending challenge against this team"); });

        Challenge challenge = Challenge.builder()
                .challengerTeam(challenger)
                .challengedTeam(challenged)
                .status(Challenge.ChallengeStatus.PENDING)
                .build();

        challengeRepository.save(challenge);

        // Notify the challenged team's captain
        notificationService.notify(
                challenged.getCaptain(),
                "⚔️ " + challenger.getTeamName() + " has challenged your team! Go to Dashboard to respond."
        );

        return challenge;
    }

    // ── Respond to challenge ───────────────────────────────
    public Challenge respondToChallenge(Long challengeId, boolean accept) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        if (challenge.getStatus() != Challenge.ChallengeStatus.PENDING) {
            throw new RuntimeException("This challenge has already been responded to");
        }

        challenge.setStatus(accept
                ? Challenge.ChallengeStatus.ACCEPTED
                : Challenge.ChallengeStatus.REJECTED);
        challenge.setRespondedAt(LocalDateTime.now());

        challengeRepository.save(challenge);

        // Notify the challenger captain about the response
        String msg = accept
                ? "✅ " + challenge.getChallengedTeam().getTeamName() + " accepted your challenge! Chat is now open. Go to Chat."
                : "❌ " + challenge.getChallengedTeam().getTeamName() + " rejected your challenge.";
        notificationService.notify(challenge.getChallengerTeam().getCaptain(), msg);

        return challenge;
    }


    public List<Challenge> getPendingChallengesForTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        return challengeRepository.findByChallengedTeam(team);
    }

    // ── Get ALL challenges for a team ──────────────────────
    public List<Challenge> getAllChallengesForTeam(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        List<Challenge> received = challengeRepository.findByChallengedTeam(team);
        List<Challenge> sent     = challengeRepository.findByChallengerTeam(team);
        List<Challenge> all = new java.util.ArrayList<>(received);
        all.addAll(sent);
        all.sort((a, b) -> {
            if (a.getSentAt() == null) return 1;
            if (b.getSentAt() == null) return -1;
            return b.getSentAt().compareTo(a.getSentAt());
        });
        return all;
    }
}