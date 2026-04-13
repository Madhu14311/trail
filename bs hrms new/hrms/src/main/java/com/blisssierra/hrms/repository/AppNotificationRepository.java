package com.blisssierra.hrms.repository;

import com.blisssierra.hrms.entity.AppNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppNotificationRepository extends JpaRepository<AppNotification, Long> {

    List<AppNotification> findByRecipientRoleOrderByCreatedAtDesc(String recipientRole);

    List<AppNotification> findByRecipientRoleAndRecipientEmployeeIdOrderByCreatedAtDesc(
            String recipientRole,
            Long recipientEmployeeId
    );
}
