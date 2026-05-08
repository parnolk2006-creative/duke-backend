package com.sap.expiry.controller;

import com.sap.expiry.entity.*;
import com.sap.expiry.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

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
        List<NotificationRecord> records = recordService.getRecordsByUserId(user.getUserId());
        model.addAttribute("user", user);
        model.addAttribute("records", records);
        model.addAttribute("totalRecords", records.size());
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