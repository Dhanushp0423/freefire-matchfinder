package com.matchfinder.service;


import com.matchfinder.entity.Challenge;
import com.matchfinder.entity.ChatMessage;
import com.matchfinder.entity.User;
import com.matchfinder.repository.ChallengeRepository;
import com.matchfinder.repository.ChatMessageRepository;
import com.matchfinder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChallengeRepository challengeRepository;
    private final UserRepository userRepository;

    public ChatMessage sendMessage(Long challengeId,
                                   String senderUsername,
                                   String content) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        if (challenge.getStatus() != Challenge.ChallengeStatus.ACCEPTED) {
            throw new RuntimeException(
                    "Chat is only available for accepted challenges");
        }

        User sender = userRepository.findByUsername(senderUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ChatMessage msg = ChatMessage.builder()
                .challenge(challenge)
                .sender(sender)
                .content(content)
                .build();

        return chatMessageRepository.save(msg);
    }

    public List<ChatMessage> getMessages(Long challengeId) {
        Challenge challenge = challengeRepository.findById(challengeId)
                .orElseThrow(() -> new RuntimeException("Challenge not found"));

        return chatMessageRepository
                .findByChallengeAndExpiresAtAfterOrderBySentAtAsc(
                        challenge, LocalDateTime.now());
    }

    public void cleanupExpiredMessages() {
        chatMessageRepository.deleteExpiredMessages(LocalDateTime.now());
    }
}