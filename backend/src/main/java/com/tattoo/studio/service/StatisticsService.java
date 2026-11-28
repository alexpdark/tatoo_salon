package com.tattoo.studio.service;

import com.tattoo.studio.dto.statistics.*;
import com.tattoo.studio.repository.StatisticsRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatisticsService {
    private final StatisticsRepository statistics;

    public StatisticsService(StatisticsRepository statistics) {
        this.statistics = statistics;
    }

    @Transactional(readOnly = true)
    public OverviewStatisticsResponse overview() {
        return new OverviewStatisticsResponse(
                statistics.countClients(),
                statistics.countMasters(),
                statistics.countAppointments(),
                statistics.countCompleted(),
                statistics.countCancelled());
    }

    @Transactional(readOnly = true)
    public AppointmentStatisticsResponse appointments() {
        List<AppointmentStatisticsResponse.NamedCount> popular = statistics.popularServices()
                .stream()
                .limit(10)
                .map(row -> new AppointmentStatisticsResponse.NamedCount(
                        (String) row[0], ((Number) row[1]).longValue()))
                .toList();
        List<AppointmentStatisticsResponse.StatusCount> byStatus =
                statistics.countAppointmentsByStatus()
                        .stream()
                        .map(row -> new AppointmentStatisticsResponse.StatusCount(
                                row[0].toString(), ((Number) row[1]).longValue()))
                        .toList();
        return new AppointmentStatisticsResponse(popular, byStatus);
    }

    @Transactional(readOnly = true)
    public RevenueStatisticsResponse revenue(LocalDate from, LocalDate to) {
        LocalDate safeFrom = from == null ? LocalDate.now(ZoneOffset.UTC).minusDays(30) : from;
        LocalDate safeTo = to == null ? LocalDate.now(ZoneOffset.UTC).plusDays(1) : to.plusDays(1);
        Instant fromInstant = safeFrom.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant toInstant = safeTo.atStartOfDay(ZoneOffset.UTC).toInstant();
        if (!fromInstant.isBefore(toInstant)) {
            throw new IllegalArgumentException("Дата начала должна быть раньше даты окончания");
        }
        BigDecimal revenue = statistics.revenue(fromInstant, toInstant);
        return new RevenueStatisticsResponse(
                safeFrom.toString(),
                safeTo.minusDays(1).toString(),
                revenue == null ? BigDecimal.ZERO : revenue);
    }

    @Transactional(readOnly = true)
    public MasterStatisticsResponse masters() {
        List<MasterStatisticsResponse.MasterWorkload> workload =
                statistics.masterWorkload()
                        .stream()
                        .map(row -> new MasterStatisticsResponse.MasterWorkload(
                                ((Number) row[0]).longValue(),
                                (String) row[1],
                                ((Number) row[2]).longValue()))
                        .toList();
        return new MasterStatisticsResponse(workload);
    }
}
