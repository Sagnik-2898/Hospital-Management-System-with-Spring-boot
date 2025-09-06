package com.hospital.dto;

import com.hospital.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String username;
    private String role;
    private String fullName;  // ✅ Added, but will be null for Admins

    public static UserResponse fromEntity(User user, String fullName) {
        String role = (user.getRole() == null) ? null : user.getRole().name();
        return new UserResponse(user.getId(), user.getUsername(), role, fullName);
    }
}
