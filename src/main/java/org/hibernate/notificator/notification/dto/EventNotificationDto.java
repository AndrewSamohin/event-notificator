package org.hibernate.notificator.notification.dto;

import org.hibernate.notificator.kafka.FieldChange;

import java.util.Map;

public class EventNotificationDto {

    private Long id;
    private Long eventId;
    private Map<String, FieldChange> changes;

    public EventNotificationDto() {
    }

    public EventNotificationDto(
            Long id,
            Long eventId,
            Map<String, FieldChange> changes
    ) {
        this.id = id;
        this.eventId = eventId;
        this.changes = changes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Map<String, FieldChange> getChanges() {
        return changes;
    }

    public void setChanges(
            Map<String, FieldChange> changes
    ) {
        this.changes = changes;
    }
}
