package com.sap.expiry.service;

import com.sap.expiry.entity.EmailTemplate;
import com.sap.expiry.repository.EmailTemplateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class EmailTemplateService {

    @Autowired
    private EmailTemplateRepository templateRepository;

    public List<EmailTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }

    public Optional<EmailTemplate> getTemplateById(Integer id) {
        return templateRepository.findById(id);
    }

    public EmailTemplate saveTemplate(EmailTemplate template) {
        template.setUpdatedAt(LocalDateTime.now());
        return templateRepository.save(template);
    }

    public void deleteTemplate(Integer id) {
        templateRepository.deleteById(id);
    }
}