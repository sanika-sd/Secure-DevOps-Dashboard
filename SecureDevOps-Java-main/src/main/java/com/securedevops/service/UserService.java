package com.securedevops.service;

import com.securedevops.dto.UserRegistrationDto;
import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsernameIgnoreCase(username.trim());
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmailIgnoreCase(email.trim().toLowerCase());
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional
    public User updateUserRole(String userId, Role newRole) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Role previousRole = user.getRole();
        user.setRole(newRole);
        User saved = userRepository.save(user);
        auditLogService.log(
                "USER_ROLE_UPDATED",
                "Changed role for user '" + saved.getUsername() + "' from " + previousRole.name() + " to " + newRole.name(),
                null
        );
        return saved;
    }

    @Transactional
    public User toggleUserEnabled(String userId, String currentUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        if (user.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new IllegalArgumentException("You cannot disable your own active administrator account.");
        }
        user.setEnabled(!user.isEnabled());
        User saved = userRepository.save(user);
        auditLogService.log(
                "USER_STATUS_UPDATED",
                (saved.isEnabled() ? "Enabled" : "Disabled") + " account for user '" + saved.getUsername() + "'",
                null
        );
        return saved;
    }

    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        String cleanUsername = (dto.getUsername() != null) ? dto.getUsername().trim() : "";
        String cleanEmail = (dto.getEmail() != null) ? dto.getEmail().trim().toLowerCase() : "";
        String cleanFullName = (dto.getFullName() != null) ? dto.getFullName().trim() : cleanUsername;

        if (cleanUsername.isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (userRepository.existsByUsernameIgnoreCase(cleanUsername)) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' is already taken.");
        }

        if (!cleanEmail.isEmpty() && userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("Email address '" + cleanEmail + "' is already registered.");
        }

        User user = new User();
        user.setId("u-" + UUID.randomUUID().toString().substring(0, 8));
        user.setUsername(cleanUsername);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setFullName(cleanFullName);
        user.setEmail(!cleanEmail.isEmpty() ? cleanEmail : cleanUsername + "@local.dev");
        user.setRole(dto.getRole() != null ? dto.getRole() : Role.ROLE_DEVELOPER);
        user.setEnabled(true);

        User saved = userRepository.save(user);

        auditLogService.log(
                "USER_REGISTERED",
                "Registered new " + saved.getRole().getDisplayName() + " account: " + saved.getUsername()
                        + " (" + saved.getEmail() + ") with role " + saved.getRole().name()
                        + " [" + saved.getRole().getAccessLevel() + "]",
                null
        );

        return saved;
    }
}
