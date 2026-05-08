package com.sap.expiry.service;

import com.sap.expiry.entity.NotificationRecord;
import com.sap.expiry.repository.NotificationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationRecordService {

    @Autowired
    private NotificationRecordRepository recordRepository;

    public List<NotificationRecord> getAllRecords() {
        return recordRepository.findAll();
    }

    public List<NotificationRecord> getRecordsByUserId(Integer userId) {
        return recordRepository.findByUser_UserId(userId);
    }

    public List<NotificationRecord> getRecordsByDepartmentId(Integer deptId) {
        return recordRepository.findByUser_Department_DepartmentId(deptId);
    }

    public Optional<NotificationRecord> getRecordById(Integer id) {
        return recordRepository.findById(id);
    }

    public NotificationRecord saveRecord(NotificationRecord record) {
        record.setUpdatedAt(LocalDateTime.now());
        return recordRepository.save(record);
    }

    public void deleteRecord(Integer id) {
        recordRepository.deleteById(id);
    }
}