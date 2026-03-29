package com.pizzashop.controller;

import com.pizzashop.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    /* ─── LOGIN ─── */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /* ─── REGISTER GET ─── */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /* ─── REGISTER POST ─── */
    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(required = false) String phone,
            Model model,
            RedirectAttributes ra
    ) {
        Map<String, String> fieldErrors = new HashMap<>();

        // --- Validate ---
        if (fullName == null || fullName.trim().length() < 2) {
            fieldErrors.put("fullName", "Full name must be at least 2 characters.");
        }
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-z]{2,}$")) {
            fieldErrors.put("email", "Please enter a valid email address.");
        }
        if (password == null || password.length() < 8) {
            fieldErrors.put("password", "Password must be at least 8 characters.");
        }
        if (!password.equals(confirmPassword)) {
            fieldErrors.put("password", "Passwords do not match.");
        }

        if (!fieldErrors.isEmpty()) {
            model.addAttribute("fieldErrors", fieldErrors);
            // Preserve filled values (except password)
            Map<String, String> dto = new HashMap<>();
            dto.put("fullName", fullName);
            dto.put("email", email);
            dto.put("phone", phone);
            model.addAttribute("registerDTO", dto);
            return "register";
        }

        // --- Try register ---

        try {
            userService.registerUser(email.trim().toLowerCase(), password, fullName.trim(), phone);
            ra.addAttribute("registered", true);
            return "redirect:/login";
        } catch (RuntimeException ex) {
            // email already taken
            fieldErrors.put("email", ex.getMessage());
            model.addAttribute("fieldErrors", fieldErrors);
            Map<String, String> dto = new HashMap<>();
            dto.put("fullName", fullName);
            dto.put("email", email);
            dto.put("phone", phone);
            model.addAttribute("registerDTO", dto);
            return "register";
        }
    }
}
