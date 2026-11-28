package com.tattoo.studio.dto.schedule;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleExceptionRequest(
        @NotNull Long masterId,
        @NotNull LocalDate exceptionDate,
        @NotNull Boolean working,
        LocalTime startTime,
        LocalTime endTime
) {
}
