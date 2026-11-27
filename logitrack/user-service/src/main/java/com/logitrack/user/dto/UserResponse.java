package com.logitrack.user.dto;

import com.logitrack.user.entity.Role;
import com.logitrack.user.entity.User;

public record UserResponse(Long id, String name, String email, Role role) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
