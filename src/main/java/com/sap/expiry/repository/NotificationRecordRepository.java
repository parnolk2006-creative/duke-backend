package com.sap.expiry.repository;

import com.sap.expiry.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Integer> {
    List<NotificationRecord> findByUser_UserId(Integer userId);
    List<NotificationRecord> findByUser_Department_DepartmentId(Integer departmentId);
}