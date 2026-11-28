package com.tattoo.studio.dto.appointment;

import com.tattoo.studio.entity.AppointmentStatus;
import java.math.BigDecimal;
import java.time.Instant;

public record AppointmentResponse(
        Long id,
        Long userId,
        String clientName,
        String clientEmail,
        String clientPhone,
        Long masterId,
        String masterName,
        Long serviceId,
        String serviceName,
        Instant startAt,
        Instant endAt,
        BigDecimal price,
        AppointmentStatus status,
        String comment,
        Instant createdAt
) {
}
