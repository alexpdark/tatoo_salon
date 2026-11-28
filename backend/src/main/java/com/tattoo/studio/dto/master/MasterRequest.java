package com.tattoo.studio.dto.master;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MasterRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 4000) String description,
        @Size(max = 255) String specialization,
        @Min(0) Integer experienceYears,
        @Size(max = 1024) String photoUrl,
        @Size(max = 32) String phone,
        @Email @Size(max = 254) String email,
        Boolean active
) {
}
