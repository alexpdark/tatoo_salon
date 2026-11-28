package com.tattoo.studio.controller;

import com.tattoo.studio.dto.schedule.*;
import com.tattoo.studio.service.ScheduleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedules")
@Tag(name = "Schedules")
public class ScheduleController {
    private final ScheduleService schedules;

    public ScheduleController(ScheduleService schedules) {
        this.schedules = schedules;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleResponse create(@Valid @RequestBody ScheduleRequest request) {
        return schedules.create(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<ScheduleResponse> findAll() {
        return schedules.findAll();
    }

    @GetMapping("/{masterId}")
    public List<ScheduleResponse> findByMaster(@PathVariable Long masterId) {
        return schedules.findByMaster(masterId);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ScheduleResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ScheduleRequest request) {
        return schedules.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        schedules.delete(id);
    }

    @PostMapping("/exceptions")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleExceptionResponse saveException(
            @Valid @RequestBody ScheduleExceptionRequest request) {
        return schedules.saveException(request);
    }

    @DeleteMapping("/exceptions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteException(@PathVariable Long id) {
        schedules.deleteException(id);
    }

    @GetMapping("/{masterId}/available-slots")
    public List<AvailableSlotResponse> availableSlots(
            @PathVariable Long masterId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Integer durationMinutes) {
        return schedules.availableSlots(masterId, date, durationMinutes);
    }
}
