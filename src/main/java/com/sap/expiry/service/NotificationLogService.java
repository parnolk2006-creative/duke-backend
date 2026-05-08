package com.sap.expiry.service;

import com.sap.expiry.entity.NotificationLog;
import com.sap.expiry.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class NotificationLogService {

    @Autowired
    private NotificationLogRepository logRepository;

    public List<NotificationLog> getAllLogs() {
        return logRepository.findAll();
    }

    public NotificationLog saveLog(NotificationLog log) {
        return logRepository.save(log);
    }
}