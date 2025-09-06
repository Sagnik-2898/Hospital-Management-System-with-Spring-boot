package com.hospital.controller;

import com.hospital.dto.LoginRequest;
import com.hospital.dto.LoginResponse;
import com.hospital.dto.RegisterRequest;
import com.hospital.service.AuthService;
import com.hospital.util.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

	@Autowired
    private  AuthService authService;
	@Autowired
    private  JwtUtil jwtUtil;

    /** ----------------------
     * ✅ REST APIs (for JSON)
     * ---------------------- */
    @PostMapping(value = "/register", consumes = "application/json", produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> registerApi(@Valid @RequestBody RegisterRequest req) {
        String msg = authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", msg, "success", true
        ));
    }

    @PostMapping(value = "/login", consumes = "application/json", produces = "application/json")
    @ResponseBody
    public ResponseEntity<?> loginApi(@Valid @RequestBody LoginRequest req) {
        LoginResponse res = authService.login(req);
        return ResponseEntity.ok(Map.of(
                "token", res.getToken(),
                "tokenType", "Bearer",
                "username", res.getUsername(),
                "role", res.getRole(),
                "success", true
        ));
    }

    @GetMapping("/validate")
    @ResponseBody
    public ResponseEntity<?> validate(@RequestHeader(value = "Authorization", required = false) String auth) {
        if (auth == null || !auth.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message","Missing token","success",false));
        }

        String token = auth.substring(7);
        if (jwtUtil.validateToken(token)) {
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "username", jwtUtil.extractUsername(token),
                    "role", jwtUtil.extractRole(token)
            ));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid token","success",false));
    }


    /** ----------------------
     * ✅ Thymeleaf Form Endpoints
     * ---------------------- */
    @PostMapping("/register-form")
    public String registerForm(@ModelAttribute RegisterRequest req, Model model) {
        try {
            String msg = authService.register(req);
            model.addAttribute("message", "✅ Registration successful! Please login.");
            return "login"; // redirects to login.html
        } catch (Exception e) {
            model.addAttribute("error", "❌ " + e.getMessage());
            model.addAttribute("registerRequest", req);
            return "register"; // stay on register page
        }
    }

    @PostMapping("/login-form")
    public String loginForm(@RequestParam String username,
                            @RequestParam String password,
                            Model model) {
        try {
            LoginResponse res = authService.login(new LoginRequest(username, password));
            model.addAttribute("message", "✅ Welcome " + res.getUsername());
            // 🔹 redirect based on role
            switch (res.getRole().name()) {
                case "ADMIN": return "redirect:/admin-dashboard";
                case "DOCTOR": return "redirect:/doctor-dashboard";
                case "NURSE": return "redirect:/nurse-dashboard";
                default: return "redirect:/patient-dashboard";
            }
        } catch (Exception e) {
            model.addAttribute("error", "❌ Invalid credentials");
            return "login";
        }
    }
}
