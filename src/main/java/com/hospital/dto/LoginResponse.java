package com.hospital.dto;

import com.hospital.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response returned after successful login.
 * Keeps a simple 3-arg constructor as well as a full-arg constructor.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private User.Role role;
    private String username;
    private String message;

    /**
     * Convenience constructor used in AuthService:
     * new LoginResponse(token, user.getRole(), user.getUsername())
     */
    public LoginResponse(String token, User.Role role, String username) {
        this.token = token;
        this.role = role;
        this.username = username;
        this.message = "Login successful";
    }
}
