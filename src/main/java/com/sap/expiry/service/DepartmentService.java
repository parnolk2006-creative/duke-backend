package com.sap.expiry.service;

import com.sap.expiry.entity.Department;
import com.sap.expiry.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public List<Department> getActiveDepartments() {
        return departmentRepository.findByIsActive("ACTIVE");
    }

    public Optional<Department> getDepartmentById(Integer id) {
        return departmentRepository.findById(id);
    }

    public Department saveDepartment(Department department) {
        department.setUpdatedAt(LocalDateTime.now());
        return departmentRepository.save(department);
    }

    public void toggleDepartmentStatus(Integer id) {
        departmentRepository.findById(id).ifPresent(dept -> {
            dept.setIsActive(dept.getIsActive().equals("ACTIVE") ? "INACTIVE" : "ACTIVE");
            dept.setUpdatedAt(LocalDateTime.now());
            departmentRepository.save(dept);
        });
    }

    public void deleteDepartment(Integer id) {
        departmentRepository.deleteById(id);
    }
}