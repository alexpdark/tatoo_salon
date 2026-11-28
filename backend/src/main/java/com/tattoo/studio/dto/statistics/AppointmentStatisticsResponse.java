package com.tattoo.studio.dto.statistics;

import java.util.List;

public record AppointmentStatisticsResponse(
        List<NamedCount> popularServices,
        List<StatusCount> appointmentsByStatus
) {
    public record NamedCount(String name, long count) {}
    public record StatusCount(String status, long count) {}
}
