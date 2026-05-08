package com.sap.expiry.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_records")
public class NotificationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer recordId;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "software_name", nullable = false)
    private String softwareName;

    @Column(name = "quantity")
    private Integer quantity;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "recipient_email")
    private String recipientEmail;

    @Column(name = "cc_email")
    private String ccEmail;

    @Column(name = "notification_day_1")
    private Integer notificationDay1;

    @Column(name = "notification_day_2")
    private Integer notificationDay2;

    @Column(name = "notification_day_3")
    private Integer notificationDay3;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // ===== GETTERS =====
    public Integer getRecordId() { return recordId; }
    public User getUser() { return user; }
    public String getSoftwareName() { return softwareName; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getRecipientEmail() { return recipientEmail; }
    public String getCcEmail() { return ccEmail; }
    public Integer getNotificationDay1() { return notificationDay1; }
    public Integer getNotificationDay2() { return notificationDay2; }
    public Integer getNotificationDay3() { return notificationDay3; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ===== SETTERS =====
    public void setRecordId(Integer recordId) { this.recordId = recordId; }
    public void setUser(User user) { this.user = user; }
    public void setSoftwareName(String softwareName) { this.softwareName = softwareName; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }
    public void setCcEmail(String ccEmail) { this.ccEmail = ccEmail; }
    public void setNotificationDay1(Integer notificationDay1) { this.notificationDay1 = notificationDay1; }
    public void setNotificationDay2(Integer notificationDay2) { this.notificationDay2 = notificationDay2; }
    public void setNotificationDay3(Integer notificationDay3) { this.notificationDay3 = notificationDay3; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}