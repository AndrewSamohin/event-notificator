package org.hibernate.notificator.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.hibernate.notificator.notification.dto.EventNotificationDto;
import org.hibernate.notificator.notification.dto.ReadRequest;
import org.hibernate.notificator.security.CustomUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
@Tag(name = "Notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Получить все непрочитанные нотификации пользователя.")
    @SecurityRequirement(name = "bearerAuth")
    public List<EventNotificationDto> getUnread(
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = user.getId();
        log.info("GET request for unread notifications, userId={}", userId);
        return notificationService.getNotifications(userId);
    }

    @PostMapping
    @Operation(summary = "Пометить нотификации, как прочитанные.")
    @SecurityRequirement(name = "bearerAuth")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAsRead(
            @RequestBody ReadRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Long userId = user.getId();
        log.info("POST request to mark notifications as read, userId={}, ids={}", userId, request.getNotificationIds());
        notificationService.markAsRead(request.getNotificationIds(), userId);
    }

}
