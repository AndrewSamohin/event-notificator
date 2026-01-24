package org.hibernate.notificator.kafka;

public record FieldChange(
        Object oldValue,
        Object newValue
) {
}
