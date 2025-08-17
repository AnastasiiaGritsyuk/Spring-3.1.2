package ru.itmentor.spring.boot_security.demo.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itmentor.spring.boot_security.demo.model.Role;
import ru.itmentor.spring.boot_security.demo.model.User;
import ru.itmentor.spring.boot_security.demo.service.UserService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class UserAdminController {
    private static final Logger logger = LoggerFactory.getLogger(UserAdminController.class);
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserAdminController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String adminPage(Model model, @AuthenticationPrincipal User user) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("currentUser", user);
        model.addAttribute("roles", userService.getAllRoles());
        return "admin";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", userService.getAllRoles());
        return "add-user";
    }

    @PostMapping
    public String createUser(@ModelAttribute("user") @Validated(User.CreateValidationGroup.class) User user,
                             BindingResult bindingResult,
                             @RequestParam(value = "selectedRoles", required = false) Set<Long> roleIds,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("allRoles", userService.getAllRoles());
            return "add-user";
        }
        if (roleIds == null || roleIds.isEmpty()) {
            model.addAttribute("error", "Select at least one role");
            model.addAttribute("allRoles", userService.getAllRoles());
            return "add-user";
        }
        try {
            Set<Role> roles = roleIds.stream()
                    .map(id -> userService.getAllRoles().stream()
                            .filter(r -> r.getId().equals(id))
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Role not found")))
                    .collect(Collectors.toSet());
            user.setRoles(roles);
            userService.saveUser(user);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", "Invalid role selected");
            model.addAttribute("allRoles", userService.getAllRoles());
            return "add-user";
        }
        return "redirect:/admin";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getUserById(id));
        model.addAttribute("allRoles", userService.getAllRoles());
        return "edit-user";
    }

    @PostMapping("/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @ModelAttribute("user") @Valid User user,
                             BindingResult bindingResult,
                             @RequestParam(value = "password", required = false) String newPassword,
                             @RequestParam("selectedRoles") Set<Long> roleIds,
                             Model model) {

        // Проверка ролей
        if (roleIds == null || roleIds.isEmpty()) {
            model.addAttribute("error", "Select at least one role");
            model.addAttribute("allRoles", userService.getAllRoles());
            return "edit-user";
        }

        // Игнорируем ошибки валидации пароля (так как он может быть пустым при редактировании)
        if (bindingResult.hasErrors()) {
            List<FieldError> errorsToKeep = bindingResult.getFieldErrors().stream()
                    .filter(error -> !error.getField().equals("password"))
                    .toList();

            if (!errorsToKeep.isEmpty()) {
                model.addAttribute("allRoles", userService.getAllRoles());
                return "edit-user";
            }
        }

        try {
            // Получаем существующего пользователя
            User existingUser = userService.getUserById(id);

            // Обновляем только измененные поля
            existingUser.setName(user.getName());
            existingUser.setAge(user.getAge());
            existingUser.setEmail(user.getEmail());

            // Обновляем пароль только если он был указан
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                existingUser.setPassword(passwordEncoder.encode(newPassword));
            }

            // Обновляем роли
            Set<Role> roles = roleIds.stream()
                    .map(roleId -> userService.getAllRoles().stream()
                            .filter(r -> r.getId().equals(roleId))
                            .findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Invalid role ID")))
                    .collect(Collectors.toSet());
            existingUser.setRoles(roles);

            userService.updateUser(id, existingUser);
        } catch (Exception e) {
            model.addAttribute("error", "Error updating user: " + e.getMessage());
            model.addAttribute("allRoles", userService.getAllRoles());
            return "edit-user";
        }

        return "redirect:/admin";
    }

    @PostMapping("/{id}/delete")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully");
        } catch (Exception e) {
            logger.error("Error deleting user", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin";
    }
}
