package com.securedevops.config;

import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        ensureUser("admin", "admin123", "System Administrator", "admin@securedevops.local", Role.ROLE_ADMIN);
        ensureUser("developer", "admin123", "Lead Developer", "developer@securedevops.local", Role.ROLE_DEVELOPER);
    }

    private void ensureUser(String username, String rawPassword, String fullName, String email, Role role) {
        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            user.setPassword(passwordEncoder.encode(rawPassword));
            user.setEnabled(true);
            user.setRole(role);
            userRepository.save(user);
            log.info("Initialized/Updated password for default user '{}'", username);
        }, () -> {
            User newUser = new User();
            newUser.setId(UUID.randomUUID().toString());
            newUser.setUsername(username);
            newUser.setPassword(passwordEncoder.encode(rawPassword));
            newUser.setFullName(fullName);
            newUser.setEmail(email);
            newUser.setRole(role);
            newUser.setEnabled(true);
            userRepository.save(newUser);
            log.info("Created default user '{}'", username);
        });
    }
}
