package com.tattoo.studio.dto.schedule;

import java.time.LocalTime;
import java.util.List;

public record ScheduleResponse(
        Long id,
        Long masterId,
        Short dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        boolean active,
        List<ScheduleBreakResponse> breaks
) {
}
