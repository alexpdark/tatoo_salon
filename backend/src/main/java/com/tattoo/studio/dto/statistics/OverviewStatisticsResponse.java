package com.tattoo.studio.dto.statistics;

public record OverviewStatisticsResponse(
        long totalClients,
        long totalMasters,
        long totalAppointments,
        long completedAppointments,
        long cancelledAppointments
) {
}
