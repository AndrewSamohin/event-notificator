package org.hibernate.notificator.notification;

import jakarta.persistence.EntityNotFoundException;
import org.apache.kafka.common.KafkaException;
import org.hibernate.notificator.kafka.EventChangeMessage;
import org.hibernate.notificator.kafka.FieldChange;
import org.hibernate.notificator.notification.dto.EventNotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @Autowired
    private EventNotificationRepository eventNotificationRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public void createNotificationsFromMessage(EventChangeMessage message) {
        if (message.subscriberIds() == null || message.subscriberIds().isEmpty()) {
            throw new IllegalArgumentException("Subscriber list must not be empty");
        }

        try {
            String changeJson = objectMapper.writeValueAsString(message.changedFields());

            for (Long userId : message.subscriberIds()) {
                EventNotificationEntity notification = new EventNotificationEntity();
                notification.setUserId(userId);
                notification.setEventId(message.eventId());
                notification.setMessage(changeJson);

                eventNotificationRepository.save(notification);
                log.info("Created notification for userId={}, eventId={}", userId, message.eventId());
            }
        } catch (KafkaException e) {
            log.error("Kafka error while creating notifications", e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while creating notifications", e);
            throw new IllegalStateException("Failed to create notifications");
        }
    }

    public List<EventNotificationDto> getNotifications(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User id must not be null");
        }

        List<EventNotificationEntity> unread =
                eventNotificationRepository.findByUserIdAndIsReadFalse(userId);
        log.info("Retrieved {} unread notifications for userId={}", unread.size(), userId);

        return unread.stream()
                     .map(this::convertToDto)
                     .toList();
    }

    public void markAsRead(List<Long> notificationIds, Long userId) {
        if (notificationIds == null || notificationIds.isEmpty()) {
            throw new IllegalArgumentException("Notification ids must not be empty");
        }

        List<EventNotificationEntity> entities =
                eventNotificationRepository.findAllById(notificationIds);
        if (entities.isEmpty()) {
            log.info("No notifications found to mark as read, userId={}", userId);
            return;
        }

        List<EventNotificationEntity> toUpdate = entities.stream()
                       .filter(entity -> entity.getUserId().equals(userId))
                       .filter(entity -> !entity.isRead())
                       .toList();

        if (toUpdate.isEmpty()) {
            log.info(
                    "No notifications belong to userId={} from ids={}",
                    userId,
                    notificationIds
            );
            return;
        }

        toUpdate.forEach(n -> n.setRead(true));
        eventNotificationRepository.saveAll(toUpdate);

        log.info("Marked {} notifications as read for userId={}",  toUpdate.size(), userId);
    }

    private EventNotificationDto convertToDto(EventNotificationEntity entity) {
        EventNotificationDto dto = new EventNotificationDto();
        dto.setId(entity.getId());
        dto.setEventId(entity.getEventId());

        try {
            Map<String, FieldChange> changes = objectMapper.readValue(
                    entity.getMessage(), new TypeReference<>() {}
            );
            dto.setChanges(changes);
        } catch (Exception e) {
            log.error("Error parsing message for notificationId={}", entity.getId(), e);
            throw new IllegalStateException("Failed to parse notification message");
        }
        return dto;
    }

}

