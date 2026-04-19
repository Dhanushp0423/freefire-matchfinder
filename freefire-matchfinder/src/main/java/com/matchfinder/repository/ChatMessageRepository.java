package com.matchfinder.repository;



import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.ChatMessage;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findByChallengeAndExpiresAtAfterOrderBySentAtAsc(
            Challenge challenge, LocalDateTime now);

    @Modifying
    @Transactional
    @Query("DELETE FROM ChatMessage m WHERE m.expiresAt < :now")
    void deleteExpiredMessages(LocalDateTime now);
}