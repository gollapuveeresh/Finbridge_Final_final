package com.finbridge.repository;

import com.finbridge.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    List<User> findByRoleAndActiveTrue(String role);
    List<User> findByRoleAndDepartmentAndActiveTrue(String role, String department);
    boolean existsByEmail(String email);
}
