package com.sap.expiry.repository;

import com.sap.expiry.entity.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Integer> {
    List<NotificationLog> findByNotificationRecord_RecordId(Integer recordId);
}