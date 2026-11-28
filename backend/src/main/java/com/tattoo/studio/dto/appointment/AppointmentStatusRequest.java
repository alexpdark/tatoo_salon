package com.tattoo.studio.dto.appointment;

import com.tattoo.studio.entity.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AppointmentStatusRequest(
        @NotNull AppointmentStatus status,
        @Size(max = 4000) String comment
) {
}
