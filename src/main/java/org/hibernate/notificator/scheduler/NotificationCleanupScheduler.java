package org.hibernate.notificator.scheduler;

import org.hibernate.notificator.notification.EventNotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class NotificationCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(NotificationCleanupScheduler.class);

    @Autowired
    private EventNotificationRepository eventNotificationRepository;

    @Value("${notification.cleanup.cron}")
    private String cleanupCron;

    @Scheduled(cron = "${notification.cleanup.cron}")
    public void cleanup() {
        LocalDateTime threshold = LocalDateTime.now().minusDays(7);
        eventNotificationRepository.deleteByCreatedAtBefore(threshold);
        log.info("Deleted old notifications created before {}", threshold);
    }

}
