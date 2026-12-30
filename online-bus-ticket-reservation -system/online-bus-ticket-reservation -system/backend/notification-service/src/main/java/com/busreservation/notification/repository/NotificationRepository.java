// ==========================================================================
// NOTIFICATION REPOSITORY
// ==========================================================================
package com.busreservation.notification.repository;

import com.busreservation.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    List<Notification> findAllByOrderByCreatedAtDesc();
}
