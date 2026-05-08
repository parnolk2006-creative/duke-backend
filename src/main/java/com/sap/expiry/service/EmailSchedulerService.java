package com.sap.expiry.service;

import com.sap.expiry.entity.*;
import com.sap.expiry.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class EmailSchedulerService {

    @Autowired
    private NotificationRecordRepository recordRepository;

    @Autowired
    private EmailTemplateRepository templateRepository;

    @Autowired
    private AdminSettingsRepository settingsRepository;

    @Autowired
    private NotificationLogRepository logRepository;

    @Autowired
    private JavaMailSender mailSender;

    // Runs every day at 8:00 AM
    @Scheduled(cron = "0 0 10 * * *")  // Runs daily at 8:00 AM
    public void checkAndSendNotifications() {
        System.out.println("=== SCHEDULER RUNNING AT " + LocalDateTime.now() + " ===");
        
        List<NotificationRecord> records = recordRepository.findAll();
        List<AdminSettings> settingsList = settingsRepository.findAll();
        if (settingsList.isEmpty()) {
            System.out.println("No admin settings found!");
            return;
        }
        AdminSettings settings = settingsList.get(0);

        List<EmailTemplate> templates = templateRepository.findAll();
        if (templates.isEmpty()) {
            System.out.println("No email templates found!");
            return;
        }
        EmailTemplate template = templates.get(0);

        LocalDate today = LocalDate.now();

        for (NotificationRecord record : records) {
            if (record.getExpiryDate() == null) continue;

            long daysLeft = ChronoUnit.DAYS.between(today, record.getExpiryDate());

            boolean shouldSend = false;
            if (record.getNotificationDay1() != null && daysLeft == record.getNotificationDay1()) {
                shouldSend = true;
                System.out.println("Notification 1 triggered for: " + record.getSoftwareName());
            }
            if (record.getNotificationDay2() != null && daysLeft == record.getNotificationDay2()) {
                shouldSend = true;
                System.out.println("Notification 2 triggered for: " + record.getSoftwareName());
            }
            if (record.getNotificationDay3() != null && daysLeft == record.getNotificationDay3()) {
                shouldSend = true;
                System.out.println("Notification 3 triggered for: " + record.getSoftwareName());
            }

            if (shouldSend) {
                sendEmail(record, template, settings, daysLeft);
            }
        }
        
        System.out.println("=== SCHEDULER COMPLETED ===");
    }

    public void sendEmailManually(NotificationRecord record) {
        System.out.println("Manual email send triggered for: " + record.getSoftwareName());
        
        List<AdminSettings> settingsList = settingsRepository.findAll();
        if (settingsList.isEmpty()) {
            System.out.println("No admin settings found!");
            return;
        }
        AdminSettings settings = settingsList.get(0);

        List<EmailTemplate> templates = templateRepository.findAll();
        if (templates.isEmpty()) {
            System.out.println("No email templates found!");
            return;
        }
        EmailTemplate template = templates.get(0);

        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate());
        sendEmail(record, template, settings, daysLeft);
    }

    public void sendEmailWithTemplate(NotificationRecord record, EmailTemplate template) {
        System.out.println("Sending email with template: " + template.getTemplateName());
        
        List<AdminSettings> settingsList = settingsRepository.findAll();
        if (settingsList.isEmpty()) {
            System.out.println("No admin settings found!");
            return;
        }
        AdminSettings settings = settingsList.get(0);
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), record.getExpiryDate());
        sendEmail(record, template, settings, daysLeft);
    }

    private void sendEmail(NotificationRecord record, EmailTemplate template,
                           AdminSettings settings, long daysLeft) {
        NotificationLog log = new NotificationLog();
        log.setNotificationRecord(record);
        log.setSentTo(record.getRecipientEmail());
        log.setCcTo(record.getCcEmail());
        log.setSentAt(LocalDateTime.now());

        try {
            String subject = fillPlaceholders(template.getSubject(), record, daysLeft, settings);
            String body = fillPlaceholders(template.getBody(), record, daysLeft, settings);

            System.out.println("Sending email to: " + record.getRecipientEmail());
            System.out.println("Subject: " + subject);
            System.out.println("Body preview: " + body.substring(0, Math.min(100, body.length())));

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(settings.getSenderEmail());
            helper.setTo(record.getRecipientEmail());

            if (record.getCcEmail() != null && !record.getCcEmail().isEmpty()) {
                helper.setCc(record.getCcEmail());
                System.out.println("CC email: " + record.getCcEmail());
            }

            helper.setSubject(subject);
            helper.setText(body, true);

            mailSender.send(message);
            log.setStatus("SUCCESS");
            System.out.println("Email sent successfully!");

        } catch (Exception e) {
            log.setStatus("FAILED");
            System.err.println("Error sending email: " + e.getMessage());
            e.printStackTrace();
        }

        logRepository.save(log);
    }

    private String fillPlaceholders(String text, NotificationRecord record,
                                    long daysLeft, AdminSettings settings) {
        if (text == null) return "";
        
        String deptName = (record.getUser() != null && record.getUser().getDepartment() != null)
                ? record.getUser().getDepartment().getDepartmentName() : "N/A";

        String softwareName = record.getSoftwareName() != null ? record.getSoftwareName() : "N/A";
        String expiryDate = record.getExpiryDate() != null ? record.getExpiryDate().toString() : "N/A";
        String quantity = record.getQuantity() != null ? record.getQuantity().toString() : "N/A";
        String amount = record.getAmount() != null ? record.getAmount().toString() : "N/A";
        String regards = settings.getRegardsText() != null ? settings.getRegardsText() : "Best Regards";
        String address = settings.getAddressText() != null ? settings.getAddressText() : "N/A";
        String daysLeftStr = String.valueOf(daysLeft);

        // Replace all placeholders
        String result = text
                .replace("{{software_name}}", softwareName)
                .replace("{{expiry_date}}", expiryDate)
                .replace("{{quantity}}", quantity)
                .replace("{{amount}}", amount)
                .replace("{{department_name}}", deptName)
                .replace("{{days_left}}", daysLeftStr)
                .replace("{{regards}}", regards)
                .replace("{{address}}", address);

        System.out.println("Placeholder replacement done. Days left: " + daysLeftStr);
        
        return result;
    }
}