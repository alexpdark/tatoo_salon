package com.tattoo.studio.dto.schedule;

import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleExceptionResponse(
        Long id,
        Long masterId,
        LocalDate exceptionDate,
        boolean working,
        LocalTime startTime,
        LocalTime endTime
) {
}
