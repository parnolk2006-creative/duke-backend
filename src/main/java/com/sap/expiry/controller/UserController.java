package com.sap.expiry.controller;

import com.sap.expiry.entity.*;
import com.sap.expiry.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired private NotificationRecordService recordService;
    @Autowired private UserService userService;
    @Autowired private AuditLogService auditLogService;

    private User getLoggedInUser(Authentication auth) {
        return userService.getUserByUsername(auth.getName()).orElse(null);
    }

    // ==================== DASHBOARD ====================
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        User user = getLoggedInUser(auth);
        if (user == null) return "redirect:/login";
        
        // Get all records for this user
        List<NotificationRecord> allRecords = recordService.getRecordsByUserId(user.getUserId());
        
        // Get TOP 3 upcoming notifications (sorted by expiry date - earliest first)
        List<NotificationRecord> top3Upcoming = allRecords.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isAfter(LocalDate.now()))
                .sorted(Comparator.comparing(NotificationRecord::getExpiryDate))
                .limit(3)
                .collect(Collectors.toList());
        
        // Count expired records
        long expiredCount = allRecords.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isBefore(LocalDate.now()))
                .count();
        
        // Count expiring soon (within 30 days)
        long expiringSoonCount = allRecords.stream()
                .filter(r -> r.getExpiryDate() != null)
                .filter(r -> r.getExpiryDate().isAfter(LocalDate.now()))
                .filter(r -> r.getExpiryDate().isBefore(LocalDate.now().plusDays(30)))
                .count();
        
        // Add to model
        model.addAttribute("user", user);
        model.addAttribute("records", allRecords);
        model.addAttribute("top3Upcoming", top3Upcoming);
        model.addAttribute("totalRecords", allRecords.size());
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        model.addAttribute("expiredCount", expiredCount);
        
        return "user/dashboard";
    }

    // ==================== RECORDS ====================
    @GetMapping("/records")
    public String records(Model model, Authentication auth) {
        User user = getLoggedInUser(auth);
        if (user == null) return "redirect:/login";
        model.addAttribute("records", recordService.getRecordsByUserId(user.getUserId()));
        model.addAttribute("newRecord", new NotificationRecord());
        model.addAttribute("user", user);
        return "user/records";
    }

    @PostMapping("/records/save")
    public String saveRecord(@ModelAttribute NotificationRecord record,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {
        User user = getLoggedInUser(auth);
        if (user == null) return "redirect:/login";
        
        record.setUser(user);
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(LocalDateTime.now());
        }
        record.setUpdatedAt(LocalDateTime.now());
        
        NotificationRecord savedRecord = recordService.saveRecord(record);
        
        // Log the action - simplified to avoid JSONB issues
        try {
            auditLogService.log("CREATE", "notification_records", user, 
                    null, "Software: " + record.getSoftwareName());
        } catch (Exception e) {
            e.printStackTrace(); // Don't fail the save if audit fails
        }
        
        redirectAttributes.addFlashAttribute("success", "Record saved successfully!");
        return "redirect:/user/records";
    }

    @GetMapping("/records/edit/{id}")
    public String editRecord(@PathVariable Integer id, Model model, Authentication auth) {
        User user = getLoggedInUser(auth);
        if (user == null) return "redirect:/login";
        model.addAttribute("records", recordService.getRecordsByUserId(user.getUserId()));
        model.addAttribute("newRecord",
                recordService.getRecordById(id).orElse(new NotificationRecord()));
        model.addAttribute("user", user);
        return "user/records";
    }

    @GetMapping("/records/delete/{id}")
    public String deleteRecord(@PathVariable Integer id,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        User user = getLoggedInUser(auth);
        recordService.getRecordById(id).ifPresent(r -> {
            try {
                auditLogService.log("DELETE", "notification_records", user,
                        "Software: " + r.getSoftwareName(), null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        recordService.deleteRecord(id);
        redirectAttributes.addFlashAttribute("success", "Record deleted!");
        return "redirect:/user/records";
    }
}