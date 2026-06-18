package com.finbridge.service;

import com.finbridge.entity.User;
import com.finbridge.exception.ResourceNotFoundException;
import com.finbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public List<User> getAllUsers() { return userRepository.findAll(); }

    public User getById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    public List<User> getConsultants() { return userRepository.findByRoleAndActiveTrue("consultant"); }

    public List<User> getConsultantsByDepartment(String department) {
        return userRepository.findByRoleAndDepartmentAndActiveTrue("consultant", department);
    }

    public User save(User user) { return userRepository.save(user); }

    public User updateActive(UUID id, boolean active) {
        User user = getById(id);
        user.setActive(active);
        return userRepository.save(user);
    }
}
