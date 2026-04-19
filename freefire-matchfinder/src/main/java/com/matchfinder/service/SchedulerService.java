package com.matchfinder.service;


import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final ChatService chatService;

    // Run every hour to delete expired chat messages (24h TTL)
    @Scheduled(fixedRate = 3_600_000)
    public void cleanupExpiredMessages() {
        chatService.cleanupExpiredMessages();
    }
}