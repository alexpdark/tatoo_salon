package com.tattoo.studio.dto.schedule;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalTime;
import java.util.List;

public record ScheduleRequest(
        @NotNull Long masterId,
        @NotNull @Min(1) @Max(7) Short dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime,
        Boolean active,
        @Valid List<ScheduleBreakRequest> breaks
) {
}
