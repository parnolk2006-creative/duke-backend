package com.sap.expiry.service;

import com.sap.expiry.entity.AdminSettings;
import com.sap.expiry.repository.AdminSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminSettingsService {

    @Autowired
    private AdminSettingsRepository settingsRepository;

    public AdminSettings getSettings() {
        List<AdminSettings> all = settingsRepository.findAll();
        if (all.isEmpty()) {
            AdminSettings settings = new AdminSettings();
            settings.setSenderEmail("");
            settings.setRegardsText("Regards, SAP Team");
            settings.setAddressText("SAP Department");
            return settingsRepository.save(settings);
        }
        return all.get(0);
    }

    public AdminSettings saveSettings(AdminSettings settings) {
        settings.setUpdatedAt(LocalDateTime.now());
        return settingsRepository.save(settings);
    }
}