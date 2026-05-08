package com.sap.expiry.controller;

import com.sap.expiry.entity.*;
import com.sap.expiry.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private DepartmentService departmentService;
    @Autowired private UserService userService;
    @Autowired private EmailTemplateService templateService;
    @Autowired private AdminSettingsService settingsService;
    @Autowired private NotificationLogService logService;
    @Autowired private AuditLogService auditLogService;
    @Autowired private NotificationRecordService recordService;
    @Autowired private EmailSchedulerService schedulerService;

    // ==================== DASHBOARD ====================
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("totalDepartments", departmentService.getAllDepartments().size());
        model.addAttribute("totalRecords", recordService.getAllRecords().size());
        model.addAttribute("totalLogs", logService.getAllLogs().size());
        return "admin/dashboard";
    }

    // ==================== DEPARTMENTS ====================
    @GetMapping("/departments")
    public String departments(Model model) {
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("newDepartment", new Department());
        return "admin/departments";
    }

    @PostMapping("/departments/save")
    public String saveDepartment(@ModelAttribute Department department,
                                  RedirectAttributes redirectAttributes) {
        departmentService.saveDepartment(department);
        redirectAttributes.addFlashAttribute("success", "Department saved successfully!");
        return "redirect:/admin/departments";
    }

    @GetMapping("/departments/toggle/{id}")
    public String toggleDepartment(@PathVariable Integer id,
                                    RedirectAttributes redirectAttributes) {
        departmentService.toggleDepartmentStatus(id);
        redirectAttributes.addFlashAttribute("success", "Department status updated!");
        return "redirect:/admin/departments";
    }

    @GetMapping("/departments/delete/{id}")
    public String deleteDepartment(@PathVariable Integer id,
                                    RedirectAttributes redirectAttributes) {
        departmentService.deleteDepartment(id);
        redirectAttributes.addFlashAttribute("success", "Department deleted!");
        return "redirect:/admin/departments";
    }

    @GetMapping("/departments/edit/{id}")
    public String editDepartment(@PathVariable Integer id, Model model) {
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("newDepartment",
                departmentService.getDepartmentById(id).orElse(new Department()));
        return "admin/departments";
    }

    // ==================== USERS ====================
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("departments", departmentService.getActiveDepartments());
        model.addAttribute("newUser", new User());
        return "admin/users";
    }

    @PostMapping("/users/save")
    public String saveUser(@ModelAttribute User user,
                            @RequestParam Integer departmentId,
                            RedirectAttributes redirectAttributes) {
        departmentService.getDepartmentById(departmentId).ifPresent(user::setDepartment);
        userService.saveUser(user);
        redirectAttributes.addFlashAttribute("success", "User saved successfully!");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/toggle/{id}")
    public String toggleUser(@PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        userService.toggleUserStatus(id);
        redirectAttributes.addFlashAttribute("success", "User status updated!");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/resetpassword/{id}")
    public String resetPassword(@PathVariable Integer id,
                                 @RequestParam String newPassword,
                                 RedirectAttributes redirectAttributes) {
        userService.resetPassword(id, newPassword);
        redirectAttributes.addFlashAttribute("success", "Password reset successfully!");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Integer id,
                              RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "User deleted!");
        return "redirect:/admin/users";
    }

    // ==================== TEMPLATES ====================
    @GetMapping("/templates")
    public String templates(Model model) {
        model.addAttribute("templates", templateService.getAllTemplates());
        model.addAttribute("newTemplate", new EmailTemplate());
        return "admin/templates";
    }

    @PostMapping("/templates/save")
    public String saveTemplate(@ModelAttribute EmailTemplate template,
                                RedirectAttributes redirectAttributes) {
        templateService.saveTemplate(template);
        redirectAttributes.addFlashAttribute("success", "Template saved successfully!");
        return "redirect:/admin/templates";
    }

    @GetMapping("/templates/delete/{id}")
    public String deleteTemplate(@PathVariable Integer id,
                                  RedirectAttributes redirectAttributes) {
        templateService.deleteTemplate(id);
        redirectAttributes.addFlashAttribute("success", "Template deleted!");
        return "redirect:/admin/templates";
    }

    @GetMapping("/templates/edit/{id}")
    public String editTemplate(@PathVariable Integer id, Model model) {
        model.addAttribute("templates", templateService.getAllTemplates());
        model.addAttribute("newTemplate",
                templateService.getTemplateById(id).orElse(new EmailTemplate()));
        return "admin/templates";
    }

    // ==================== SETTINGS ====================
    @GetMapping("/settings")
    public String settings(Model model) {
        model.addAttribute("settings", settingsService.getSettings());
        return "admin/settings";
    }

    @PostMapping("/settings/save")
    public String saveSettings(@ModelAttribute AdminSettings settings,
                                RedirectAttributes redirectAttributes) {
        settingsService.saveSettings(settings);
        redirectAttributes.addFlashAttribute("success", "Settings saved successfully!");
        return "redirect:/admin/settings";
    }

    // ==================== MANUAL NOTIFICATION ====================
    @GetMapping("/notify/{recordId}")
    public String manualNotify(@PathVariable Integer recordId,
                                @RequestParam(required = false) Integer templateId,
                                RedirectAttributes redirectAttributes) {
        recordService.getRecordById(recordId).ifPresent(record -> {
            if (templateId != null) {
                templateService.getTemplateById(templateId)
                        .ifPresent(t -> schedulerService.sendEmailWithTemplate(record, t));
            } else {
                schedulerService.sendEmailManually(record);
            }
        });
        redirectAttributes.addFlashAttribute("success", "Notification sent!");
        return "redirect:/admin/logs";
    }

    @GetMapping("/notify/select/{recordId}")
    public String selectTemplateForNotify(@PathVariable Integer recordId, Model model) {
        model.addAttribute("record",
                recordService.getRecordById(recordId).orElse(null));
        model.addAttribute("templates", templateService.getAllTemplates());
        return "admin/notify-select";
    }

    // ==================== LOGS ====================
    @GetMapping("/logs")
    public String logs(Model model) {
        model.addAttribute("logs", logService.getAllLogs());
        model.addAttribute("records", recordService.getAllRecords());
        model.addAttribute("templates", templateService.getAllTemplates());
        return "admin/logs";
    }

    // ==================== AUDIT ====================
    @GetMapping("/audit")
    public String audit(Model model) {
        model.addAttribute("auditLogs", auditLogService.getAllAuditLogs());
        return "admin/audit";
    }
}