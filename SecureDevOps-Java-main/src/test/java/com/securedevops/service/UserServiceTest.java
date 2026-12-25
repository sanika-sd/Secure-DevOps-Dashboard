package com.securedevops.service;

import com.securedevops.dto.UserRegistrationDto;
import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUserSuccess() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("newdev");
        dto.setPassword("secretPass123");
        dto.setFullName("New Developer");
        dto.setEmail("newdev@example.com");
        dto.setRole(Role.ROLE_DEVELOPER);

        when(userRepository.existsByUsernameIgnoreCase("newdev")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("newdev@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secretPass123")).thenReturn("$2a$10$encodedHash...");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = userService.registerUser(dto);

        assertNotNull(user);
        assertEquals("newdev", user.getUsername());
        assertEquals("$2a$10$encodedHash...", user.getPassword());
        assertEquals("New Developer", user.getFullName());
        assertEquals(Role.ROLE_DEVELOPER, user.getRole());
        verify(auditLogService, times(1)).log(eq("USER_REGISTERED"), anyString(), isNull());
    }

    @Test
    void testRegisterUserDuplicateUsernameThrowsException() {
        UserRegistrationDto dto = new UserRegistrationDto();
        dto.setUsername("existinguser");

        when(userRepository.existsByUsernameIgnoreCase("existinguser")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> userService.registerUser(dto));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testRegisterAdministratorAndAuditorWithProperRoleInfo() {
        when(userRepository.existsByUsernameIgnoreCase(anyString())).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedHash...");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserRegistrationDto adminDto = new UserRegistrationDto();
        adminDto.setUsername("secadmin");
        adminDto.setPassword("adminPass123");
        adminDto.setFullName("Security Admin");
        adminDto.setEmail("secadmin@example.com");
        adminDto.setRole(Role.ROLE_ADMIN);

        User adminUser = userService.registerUser(adminDto);
        assertEquals(Role.ROLE_ADMIN, adminUser.getRole());
        assertEquals("Administrator", adminUser.getRole().getDisplayName());
        assertEquals("Full Administrative Control", adminUser.getRole().getAccessLevel());

        UserRegistrationDto auditorDto = new UserRegistrationDto();
        auditorDto.setUsername("complianceauditor");
        auditorDto.setPassword("auditPass123");
        auditorDto.setFullName("Compliance Auditor");
        auditorDto.setEmail("auditor@example.com");
        auditorDto.setRole(Role.ROLE_AUDITOR);

        User auditorUser = userService.registerUser(auditorDto);
        assertEquals(Role.ROLE_AUDITOR, auditorUser.getRole());
        assertEquals("Auditor", auditorUser.getRole().getDisplayName());
        assertEquals("Read-Only Compliance & Governance", auditorUser.getRole().getAccessLevel());

        verify(auditLogService, times(1)).log(eq("USER_REGISTERED"), contains("Administrator account: secadmin"), isNull());
        verify(auditLogService, times(1)).log(eq("USER_REGISTERED"), contains("Auditor account: complianceauditor"), isNull());
    }
}
