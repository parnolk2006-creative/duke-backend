package com.sap.expiry.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notification_log")
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer logId;

    @ManyToOne
    @JoinColumn(name = "record_id")
    private NotificationRecord notificationRecord;

    @Column(name = "sent_to")
    private String sentTo;

    @Column(name = "cc_to")
    private String ccTo;

    @Column(name = "status")
    private String status;

    @Column(name = "sent_at")
    private LocalDateTime sentAt = LocalDateTime.now();
}