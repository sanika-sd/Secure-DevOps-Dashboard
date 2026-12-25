package com.securedevops.controller;

import com.securedevops.dto.UserRegistrationDto;
import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute("roles")
    public Role[] availableRoles() {
        return Role.values();
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        Object roleError = session.getAttribute("LOGIN_ROLE_ERROR");
        if (roleError != null) {
            model.addAttribute("roleErrorMessage", roleError.toString());
            session.removeAttribute("LOGIN_ROLE_ERROR");
        }
        Object attemptedRole = session.getAttribute("LOGIN_ATTEMPTED_ROLE");
        if (attemptedRole != null) {
            model.addAttribute("attemptedRole", attemptedRole.toString());
            session.removeAttribute("LOGIN_ATTEMPTED_ROLE");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("userDto") UserRegistrationDto userDto,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        if (userDto.getUsername() != null && !userDto.getUsername().isBlank() && userService.usernameExists(userDto.getUsername())) {
            bindingResult.rejectValue("username", "error.userDto", "Username '" + userDto.getUsername().trim() + "' is already taken.");
        }

        if (userDto.getEmail() != null && !userDto.getEmail().isBlank() && userService.emailExists(userDto.getEmail())) {
            bindingResult.rejectValue("email", "error.userDto", "Email address '" + userDto.getEmail().trim().toLowerCase() + "' is already registered.");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            User savedUser = userService.registerUser(userDto);
            Role assignedRole = savedUser.getRole();
            redirectAttributes.addFlashAttribute(
                    "registrationSuccess",
                    "Account '" + savedUser.getUsername() + "' created successfully with " + assignedRole.getDisplayName() + " (" + assignedRole.name() + ") access."
            );
            redirectAttributes.addFlashAttribute("registeredUsername", savedUser.getUsername());
            redirectAttributes.addFlashAttribute("registeredFullName", savedUser.getFullName());
            redirectAttributes.addFlashAttribute("registeredEmail", savedUser.getEmail());
            redirectAttributes.addFlashAttribute("registeredRole", assignedRole);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
    }
}
