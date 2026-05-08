package com.sap.expiry.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "admin_settings")
public class AdminSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer settingId;

    @Column(name = "sender_email")
    private String senderEmail;

    @Column(name = "regards_text", columnDefinition = "TEXT")
    private String regardsText;

    @Column(name = "address_text", columnDefinition = "TEXT")
    private String addressText;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // ===== GETTERS =====
    public Integer getSettingId() { return settingId; }
    public String getSenderEmail() { return senderEmail; }
    public String getRegardsText() { return regardsText; }
    public String getAddressText() { return addressText; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // ===== SETTERS =====
    public void setSettingId(Integer settingId) { this.settingId = settingId; }
    public void setSenderEmail(String senderEmail) { this.senderEmail = senderEmail; }
    public void setRegardsText(String regardsText) { this.regardsText = regardsText; }
    public void setAddressText(String addressText) { this.addressText = addressText; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}