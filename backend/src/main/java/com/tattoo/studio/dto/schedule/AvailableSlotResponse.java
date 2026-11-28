package com.tattoo.studio.dto.schedule;

import java.time.Instant;

public record AvailableSlotResponse(Instant startAt, Instant endAt) {
}
