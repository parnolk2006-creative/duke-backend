package com.sap.expiry.repository;

import com.sap.expiry.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByUsername(String username);
    List<User> findByDepartment_DepartmentId(Integer departmentId);
    List<User> findByIsActive(String isActive);
}