package org.hibernate.notificator.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventNotificationRepository extends JpaRepository<EventNotificationEntity, Long> {

    List<EventNotificationEntity> findByUserIdAndIsReadFalse(Long userId);

    void deleteByCreatedAtBefore(LocalDateTime threshold);

}
