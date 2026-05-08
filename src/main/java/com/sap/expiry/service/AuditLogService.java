package com.sap.expiry.service;

import com.sap.expiry.entity.AuditLog;
import com.sap.expiry.entity.User;
import com.sap.expiry.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public List<AuditLog> getAllAuditLogs() {
        return auditLogRepository.findAll();
    }

    public void log(String action, String tableName, User performedBy,
                    String oldValues, String newValues) {
        AuditLog audit = new AuditLog();
        audit.setAction(action);
        audit.setTableName(tableName);
        audit.setPerformedBy(performedBy);
        // Store as regular text, not JSONB
        audit.setOldValues(oldValues != null ? oldValues : "");
        audit.setNewValues(newValues != null ? newValues : "");
        audit.setPerformedAt(LocalDateTime.now());
        auditLogRepository.save(audit);
    }
}