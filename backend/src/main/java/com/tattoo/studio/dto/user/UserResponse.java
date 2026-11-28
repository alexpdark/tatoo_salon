package com.tattoo.studio.dto.user;

import com.tattoo.studio.entity.Role;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Данные пользователя")
public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        Role role,
        boolean active
) {
}
