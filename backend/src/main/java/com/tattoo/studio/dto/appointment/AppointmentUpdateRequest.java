package com.tattoo.studio.dto.appointment;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record AppointmentUpdateRequest(
        @NotNull Long masterId,
        @NotNull Long serviceId,
        @NotNull @Future Instant startAt,
        @Size(max = 4000) String comment
) {
}
