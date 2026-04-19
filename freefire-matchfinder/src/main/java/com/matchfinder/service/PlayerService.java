package com.matchfinder.service;



import com.matchfinder.dto.PlayerDto;
import com.matchfinder.entity.Player;
import com.matchfinder.entity.Team;
import com.matchfinder.repository.PlayerRepository;
import com.matchfinder.repository.TeamRepository;
import com.matchfinder.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Value("${app.upload.dir:uploads/}")
    private String uploadDir;

    private static final int MAX_PLAYERS = 4;

    // ── Add player ─────────────────────────────────────────
    @Transactional
    public Player addPlayer(Long teamId, PlayerDto dto,
                            MultipartFile image, String captainUsername) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new RuntimeException("Team not found"));

        if (!team.getCaptain().getUsername().equals(captainUsername)) {
            throw new RuntimeException("Only the captain can add players");
        }

        // Use native count to avoid cache skewing the count
        long currentCount = playerRepository.countByTeam(team);
        if (currentCount >= MAX_PLAYERS) {
            throw new RuntimeException("Team already has 4 players. Remove one first.");
        }

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = saveImage(image);
        }

        Player player = Player.builder()
                .playerName(dto.getPlayerName())
                .freefireUid(dto.getFreefireUid())
                .profileImageUrl(imageUrl)
                .team(team)
                .build();

        return playerRepository.save(player);
    }

    // ── Get players by team — uses native query to bypass cache ───
    public List<Player> getPlayersByTeam(Long teamId) {
        // Native query — goes straight to DB, bypasses any Hibernate
        // first/second-level cache that might still hold deleted players
        return playerRepository.findByTeamIdNative(teamId);
    }

    // ── Remove player — uses native DELETE to bypass cache ────────
    @Transactional
    public void removePlayer(Long playerId, String captainUsername) {
        // Load player to verify ownership
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new RuntimeException("Player not found"));

        if (!player.getTeam().getCaptain().getUsername().equals(captainUsername)) {
            throw new RuntimeException("Only the captain can remove players");
        }

        // Delete profile image file if exists
        if (player.getProfileImageUrl() != null) {
            try {
                Files.deleteIfExists(Paths.get(player.getProfileImageUrl()));
            } catch (IOException e) {
                // silent — file deletion failure doesn't break the operation
            }
        }

        // Native DELETE — bypasses Hibernate com.matchfinder.entity cache completely
        // This is the critical fix: standard deleteById() was leaving
        // the player in Hibernate's first-level cache, causing it to
        // reappear in subsequent fetches within the same session
        playerRepository.deleteByIdNative(playerId);

        // Evict all cached entities so no stale data remains
        entityManager.flush();
        entityManager.clear();
    }

    // ── Save image file ────────────────────────────────────
    private String saveImage(MultipartFile file) {
        try {
            String ext      = getExtension(file.getOriginalFilename());
            String filename = UUID.randomUUID() + ext;
            Path   dir      = Paths.get(uploadDir + "players/");
            Files.createDirectories(dir);
            Files.copy(file.getInputStream(),
                    dir.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
            return uploadDir + "players/" + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save image: " + e.getMessage());
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf('.'));
    }
}