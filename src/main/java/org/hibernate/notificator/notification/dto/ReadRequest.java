package org.hibernate.notificator.notification.dto;

import java.util.List;

public class ReadRequest {

    private List<Long> notificationIds;

    public ReadRequest() {
    }

    public ReadRequest(List<Long> notificationIds) {
        this.notificationIds = notificationIds;
    }

    public List<Long> getNotificationIds() {
        return notificationIds;
    }

    public void setNotificationIds(
            List<Long> notificationIds
    ) {
        this.notificationIds = notificationIds;
    }
}
