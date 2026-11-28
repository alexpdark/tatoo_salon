package com.tattoo.studio.controller;

import com.tattoo.studio.dto.statistics.*;
import com.tattoo.studio.service.StatisticsService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/statistics")
@Tag(name = "Statistics")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class StatisticsController {
    private final StatisticsService statistics;

    public StatisticsController(StatisticsService statistics) {
        this.statistics = statistics;
    }

    @GetMapping("/overview")
    public OverviewStatisticsResponse overview() {
        return statistics.overview();
    }

    @GetMapping("/appointments")
    public AppointmentStatisticsResponse appointments() {
        return statistics.appointments();
    }

    @GetMapping("/revenue")
    public RevenueStatisticsResponse revenue(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return statistics.revenue(from, to);
    }

    @GetMapping("/masters")
    public MasterStatisticsResponse masters() {
        return statistics.masters();
    }
}
