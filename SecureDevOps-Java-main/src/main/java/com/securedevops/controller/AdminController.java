package com.securedevops.controller;

import com.securedevops.entity.Role;
import com.securedevops.entity.User;
import com.securedevops.security.SecurityUtils;
import com.securedevops.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        model.addAttribute("adminCount", users.stream().filter(u -> u.getRole() == Role.ROLE_ADMIN).count());
        model.addAttribute("developerCount", users.stream().filter(u -> u.getRole() == Role.ROLE_DEVELOPER).count());
        model.addAttribute("auditorCount", users.stream().filter(u -> u.getRole() == Role.ROLE_AUDITOR).count());
        model.addAttribute("currentUsername", SecurityUtils.getCurrentUsername().orElse(""));
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String updateUserRole(@PathVariable String id,
                                 @RequestParam("role") Role role,
                                 RedirectAttributes redirectAttributes) {
        try {
            User updated = userService.updateUserRole(id, role);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Updated role for '" + updated.getUsername() + "' to " + role.getDisplayName() + " (" + role.name() + ").");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable String id, RedirectAttributes redirectAttributes) {
        try {
            User updated = userService.toggleUserEnabled(id, SecurityUtils.getCurrentUsername().orElse(""));
            redirectAttributes.addFlashAttribute("successMessage",
                    "User '" + updated.getUsername() + "' is now " + (updated.isEnabled() ? "ACTIVE" : "DISABLED") + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
