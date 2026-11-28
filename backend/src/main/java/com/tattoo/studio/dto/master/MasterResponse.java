package com.tattoo.studio.dto.master;

public record MasterResponse(
        Long id,
        String firstName,
        String lastName,
        String description,
        String specialization,
        Integer experienceYears,
        String photoUrl,
        String phone,
        String email,
        boolean active
) {
}
