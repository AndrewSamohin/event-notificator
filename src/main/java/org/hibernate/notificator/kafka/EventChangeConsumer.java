package org.hibernate.notificator.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.hibernate.notificator.notification.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
public class EventChangeConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventChangeConsumer.class);

    private final NotificationService notificationService;

    private final ObjectMapper objectMapper;

    public EventChangeConsumer(
            NotificationService notificationService,
            ObjectMapper objectMapper
    ) {
        this.notificationService = notificationService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "event-changes", groupId = "event-notificator-group")
    public void consume(ConsumerRecord<String, String> record) {
        log.info("Raw message received: key={}, offset={}", record.key(), record.offset());

        try {
            EventChangeMessage message =
                    objectMapper.readValue(record.value(), EventChangeMessage.class);

            log.info("Received event change message: eventId={}", message.eventId());

            notificationService.createNotificationsFromMessage(message);
        } catch (Exception e) {
            log.error("Failed to process message: {}", record.value(), e);
        }
    }
}
