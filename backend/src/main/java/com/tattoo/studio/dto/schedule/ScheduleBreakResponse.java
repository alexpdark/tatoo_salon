package com.tattoo.studio.dto.schedule;

import java.time.LocalTime;

public record ScheduleBreakResponse(Long id, LocalTime startTime, LocalTime endTime) {
}
