package com.tutorhub.user.auth.dto;

import com.tutorhub.user.user.Role;
import java.util.UUID;

public record UserResponse(UUID id, String email, String name, Role role) {
}