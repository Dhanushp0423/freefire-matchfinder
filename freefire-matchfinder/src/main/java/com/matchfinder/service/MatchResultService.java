package com.matchfinder.service;


import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.District;
import com.matchfinder.entity.MatchResult;
import com.matchfinder.entity.Team;
import com.matchfinder.repository.ChallengeRepository;
import com.matchfinder.repository.MatchResultRepository;
import com.matchfinder.repository.TeamRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MatchResultService {

    private final MatchResultRepository matchResultRepository;
    private final ChallengeRepository challengeRepository;
    private final TeamRepository teamRepository;
    private final NotificationService notificationService;

    // ── Create pending result when challenge is accepted ───
    @Transactional
    public MatchResult createPendingResult(Long challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        // Only create if one doesn't already exist
        return matchResultRepository.findByChallenge(challenge)
                .orElseGet(() -> matchResultRepository.save(
                        MatchResult.builder()
                                .challenge(challenge)
                                .status(MatchResult.ResultStatus.PENDING)
                                .build()
                ));
    }

    // ── Report result (called by a captain) ───────────────
    @Transactional
    public MatchResult reportResult(Long challengeId,
                                    Long reportingTeamId,
                                    Long reportedWinnerTeamId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        MatchResult result = matchResultRepository.findByChallenge(challenge)
                .orElseGet(() -> matchResultRepository.save(
                        MatchResult.builder()
                                .challenge(challenge)
                                .status(MatchResult.ResultStatus.PENDING)
                                .build()
                ));

        Team reportedWinner = teamRepository.findById(reportedWinnerTeamId)
                .orElseThrow(() -> new RuntimeException("Winner team not found"));
        Team reportingTeam  = teamRepository.findById(reportingTeamId)
                .orElseThrow(() -> new RuntimeException("Reporting team not found"));

        Long challengerTeamId = challenge.getChallengerTeam().getId();
        Long challengedTeamId = challenge.getChallengedTeam().getId();

        // Set the report based on which team is reporting
        if (reportingTeamId.equals(challengerTeamId)) {
            result.setChallengerReportedWinner(reportedWinner);
        } else if (reportingTeamId.equals(challengedTeamId)) {
            result.setChallengedReportedWinner(reportedWinner);
        } else {
            throw new RuntimeException("You are not part of this challenge");
        }

        // Check if both teams have reported
        if (result.getChallengerReportedWinner() != null
                && result.getChallengedReportedWinner() != null) {

            Long cReportedId  = result.getChallengerReportedWinner().getId();
            Long cRReportedId = result.getChallengedReportedWinner().getId();

            if (cReportedId.equals(cRReportedId)) {
                // ── Both agree — confirm the result ──────
                result.setWinnerTeam(reportedWinner);
                Team loserTeam = reportedWinnerTeamId.equals(challengerTeamId)
                        ? challenge.getChallengedTeam()
                        : challenge.getChallengerTeam();
                result.setLoserTeam(loserTeam);
                result.setStatus(MatchResult.ResultStatus.CONFIRMED);
                result.setConfirmedAt(LocalDateTime.now());

                // Update win/loss stats for both teams
                updateStats(reportedWinner.getId(), true);
                updateStats(loserTeam.getId(), false);

                // Notify both captains
                notificationService.notify(reportedWinner.getCaptain(),
                        "🏆 Match result confirmed! " + reportedWinner.getTeamName() + " Won!");
                notificationService.notify(loserTeam.getCaptain(),
                        "💪 Match result confirmed. Better luck next time!");

            } else {
                // ── Teams disagree — mark as disputed ────
                result.setStatus(MatchResult.ResultStatus.DISPUTED);
                // Notify admin (implement via notification to all admins or log)
                notificationService.notify(challenge.getChallengerTeam().getCaptain(),
                        "⚠️ Match result disputed! Reports don't match. Admin will review.");
                notificationService.notify(challenge.getChallengedTeam().getCaptain(),
                        "⚠️ Match result disputed! Reports don't match. Admin will review.");
            }
        }

        return matchResultRepository.save(result);
    }

    // ── Update team win/loss counts ────────────────────────
    @Transactional
    public void updateStats(Long teamId, boolean won) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));
        team.setTotalMatches(team.getTotalMatches() + 1);
        if (won) team.setWonMatches(team.getWonMatches() + 1);
        else     team.setLostMatches(team.getLostMatches() + 1);
        teamRepository.save(team);
    }

    // ── Admin resolve disputed match ───────────────────────
    @Transactional
    public MatchResult adminResolve(Long resultId, Long winnerTeamId) {
        MatchResult result = matchResultRepository.findById(resultId)
                .orElseThrow(() -> new RuntimeException("Result not found"));

        Team winner = teamRepository.findById(winnerTeamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        Long challengerTeamId = result.getChallenge().getChallengerTeam().getId();
        Team loser = winnerTeamId.equals(challengerTeamId)
                ? result.getChallenge().getChallengedTeam()
                : result.getChallenge().getChallengerTeam();

        result.setWinnerTeam(winner);
        result.setLoserTeam(loser);
        result.setStatus(MatchResult.ResultStatus.ADMIN_RESOLVED);
        result.setConfirmedAt(LocalDateTime.now());

        updateStats(winner.getId(), true);
        updateStats(loser.getId(), false);

        return matchResultRepository.save(result);
    }

    // ── Get result for a challenge ─────────────────────────
    public Optional<MatchResult> getResult(Long challengeId) {
        return matchResultRepository.findByChallengeId(challengeId);
    }

    // ── Leaderboard — all TN teams ─────────────────────────
    public List<Map<String, Object>> getLeaderboard() {
        return buildLeaderboardFromTeams(
                teamRepository.findAllByOrderByWonMatchesDescTotalMatchesDesc()
        );
    }

    // ── Leaderboard — by district ──────────────────────────
    public List<Map<String, Object>> getLeaderboardByDistrict(District district) {
        return buildLeaderboardFromTeams(
                teamRepository.findByDistrictOrderByWonMatchesDescTotalMatchesDesc(district)
        );
    }

    // ── Request play again — creates fresh challenge same teams ──
    @Transactional
    public Challenge requestPlayAgain(Long challengeId) {
        Challenge original =
                challengeRepository.findById(challengeId)
                        .orElseThrow(() -> new RuntimeException("Challenge not found"));

        // New challenge: roles swapped (challenged now challenges back)
        Challenge rematch =
                Challenge.builder()
                        .challengerTeam(original.getChallengedTeam())
                        .challengedTeam(original.getChallengerTeam())
                        .status(Challenge.ChallengeStatus.PENDING)
                        .build();

        challengeRepository.save(rematch);

        // Notify the original challenger
        notificationService.notify(
                original.getChallengerTeam().getCaptain(),
                "🔄 " + original.getChallengedTeam().getTeamName()
                        + " wants a rematch! Go to Dashboard to accept.");
        return rematch;
    }

    // ── Complete match — marks challenge as COMPLETED ─────
    @Transactional
    public void completeMatch(Long challengeId) {
        Challenge challenge =
                challengeRepository.findById(challengeId)
                        .orElseThrow(() -> new RuntimeException("Challenge not found"));
        challenge.setStatus(
                Challenge.ChallengeStatus.COMPLETED);
        challengeRepository.save(challenge);
    }

    private List<Map<String, Object>> buildLeaderboardFromTeams(List<Team> teams) {
        List<Map<String, Object>> result = new ArrayList<>();
        int rank = 1;
        for (Team t : teams) {
            if (t.getTotalMatches() == 0) continue; // skip teams with no matches
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("rank",         rank++);
            row.put("teamId",       t.getId());
            row.put("teamName",     t.getTeamName());
            row.put("district",     t.getDistrict());
            row.put("logoUrl",      t.getLogoUrl());
            row.put("totalMatches", t.getTotalMatches());
            row.put("wonMatches",   t.getWonMatches());
            row.put("lostMatches",  t.getLostMatches());
            row.put("winRate",      t.getWinRate());
            result.add(row);
        }
        return result;
    }
}