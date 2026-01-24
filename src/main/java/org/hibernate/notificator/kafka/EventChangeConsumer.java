package org.hibernate.notificator.kafka;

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

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "event-changes", groupId = "event-notificator-group")
    public void consume(
            ConsumerRecord<String, EventChangeMessage> record,
            Acknowledgment acknowledgment
    ) {
        EventChangeMessage message = record.value();
        log.info("Received event change message: eventId={}, key={}", message.eventId(), record.key());

        try {
            log.info("Received message with type: {}", message.getClass().getName());
            notificationService.createNotificationsFromMessage(message);
            acknowledgment.acknowledge();
        } catch (Exception e) {
            log.error("Error processing Kafka message: {}", message, e);
        }
    }
}
