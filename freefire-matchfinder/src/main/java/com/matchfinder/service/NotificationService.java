package com.matchfinder.service;



import com.matchfinder.entity.Notification;
import com.matchfinder.entity.User;
import com.matchfinder.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    // Save notification to DB and push via WebSocket in real-time
    public void notify(User recipient, String message) {
        Notification n = Notification.builder()
                .recipient(recipient)
                .message(message)
                .isRead(false)
                .build();
        notificationRepository.save(n);

        // Push live to user via WebSocket
        try {
            messagingTemplate.convertAndSendToUser(
                    recipient.getUsername(),
                    "/queue/notifications",
                    java.util.Map.of(
                            "message", message,
                            "title",   "FireMatchX Notification"
                    )
            );
        } catch (Exception e) {
            // Silent — WS push failure doesn't break notification saving
        }
    }

    public List<Notification> getUnreadForUser(User user) {
        return notificationRepository.findByRecipientAndIsReadFalse(user);
    }
}