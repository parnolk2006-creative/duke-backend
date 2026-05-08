package com.sap.expiry.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer auditId;

    @Column(name = "action")
    private String action;

    @Column(name = "table_name")
    private String tableName;

    @ManyToOne
    @JoinColumn(name = "performed_by")
    private User performedBy;

    @Column(name = "performed_at")
    private LocalDateTime performedAt = LocalDateTime.now();

    @Column(name = "old_values", columnDefinition = "TEXT")
    private String oldValues;

    @Column(name = "new_values", columnDefinition = "TEXT")
    private String newValues;

    // ===== GETTERS =====
    public Integer getAuditId() { return auditId; }
    public String getAction() { return action; }
    public String getTableName() { return tableName; }
    public User getPerformedBy() { return performedBy; }
    public LocalDateTime getPerformedAt() { return performedAt; }
    public String getOldValues() { return oldValues; }
    public String getNewValues() { return newValues; }

    // ===== SETTERS =====
    public void setAuditId(Integer auditId) { this.auditId = auditId; }
    public void setAction(String action) { this.action = action; }
    public void setTableName(String tableName) { this.tableName = tableName; }
    public void setPerformedBy(User performedBy) { this.performedBy = performedBy; }
    public void setPerformedAt(LocalDateTime performedAt) { this.performedAt = performedAt; }
    public void setOldValues(String oldValues) { this.oldValues = oldValues; }
    public void setNewValues(String newValues) { this.newValues = newValues; }
}