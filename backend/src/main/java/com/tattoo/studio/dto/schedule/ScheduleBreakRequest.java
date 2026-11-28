package com.tattoo.studio.dto.schedule;

import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;

public record ScheduleBreakRequest(
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {
}
