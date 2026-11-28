package com.tattoo.studio.service;

import com.tattoo.studio.dto.schedule.*;
import com.tattoo.studio.entity.*;
import com.tattoo.studio.repository.*;
import jakarta.persistence.EntityNotFoundException;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {
    private final ScheduleRepository schedules;
    private final ScheduleBreakRepository breaks;
    private final ScheduleExceptionRepository exceptions;
    private final MasterRepository masters;
    private final AppointmentRepository appointments;
    private final ZoneId studioZone;

    public ScheduleService(
            ScheduleRepository schedules,
            ScheduleBreakRepository breaks,
            ScheduleExceptionRepository exceptions,
            MasterRepository masters,
            AppointmentRepository appointments,
            @Value("${app.studio.time-zone:Europe/Moscow}") String zone) {
        this.schedules = schedules;
        this.breaks = breaks;
        this.exceptions = exceptions;
        this.masters = masters;
        this.appointments = appointments;
        this.studioZone = ZoneId.of(zone);
    }

    @Transactional
    public ScheduleResponse create(ScheduleRequest request) {
        Master master = getMaster(request.masterId());
        schedules.findByMasterIdAndDayOfWeekAndActiveTrue(request.masterId(), request.dayOfWeek())
                .ifPresent(existing -> {
                    throw new IllegalArgumentException("Расписание на этот день уже задано");
                });
        validateSchedule(request.startTime(), request.endTime(), request.breaks());

        Schedule schedule = new Schedule();
        schedule.setMaster(master);
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setActive(request.active() == null || request.active());
        schedule = schedules.save(schedule);
        saveBreaks(schedule, request.breaks());
        return toResponse(schedule);
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> findAll() {
        return schedules.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> findByMaster(Long masterId) {
        getMaster(masterId);
        return schedules.findByMasterIdAndActiveTrueOrderByDayOfWeekAsc(masterId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ScheduleResponse update(Long id, ScheduleRequest request) {
        Schedule schedule = schedules.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Расписание не найдено"));
        validateSchedule(request.startTime(), request.endTime(), request.breaks());
        schedule.setMaster(getMaster(request.masterId()));
        schedule.setDayOfWeek(request.dayOfWeek());
        schedule.setStartTime(request.startTime());
        schedule.setEndTime(request.endTime());
        schedule.setActive(request.active() == null || request.active());
        schedule = schedules.save(schedule);
        breaks.findByScheduleId(id).forEach(breaks::delete);
        saveBreaks(schedule, request.breaks());
        return toResponse(schedule);
    }

    @Transactional
    public void delete(Long id) {
        Schedule schedule = schedules.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Расписание не найдено"));
        schedules.delete(schedule);
    }

    @Transactional
    public ScheduleExceptionResponse saveException(ScheduleExceptionRequest request) {
        Master master = getMaster(request.masterId());
        if (Boolean.TRUE.equals(request.working())
                && (request.startTime() == null
                || request.endTime() == null
                || !request.startTime().isBefore(request.endTime()))) {
            throw new IllegalArgumentException("Для рабочего исключения нужны корректные времена");
        }
        ScheduleException scheduleException = exceptions
                .findByMasterIdAndExceptionDate(request.masterId(), request.exceptionDate())
                .orElse(new ScheduleException());
        scheduleException.setMaster(master);
        scheduleException.setExceptionDate(request.exceptionDate());
        scheduleException.setWorking(Boolean.TRUE.equals(request.working()));
        scheduleException.setStartTime(Boolean.TRUE.equals(request.working()) ? request.startTime() : null);
        scheduleException.setEndTime(Boolean.TRUE.equals(request.working()) ? request.endTime() : null);
        scheduleException = exceptions.save(scheduleException);
        return new ScheduleExceptionResponse(
                scheduleException.getId(),
                master.getId(),
                scheduleException.getExceptionDate(),
                scheduleException.isWorking(),
                scheduleException.getStartTime(),
                scheduleException.getEndTime());
    }

    @Transactional
    public void deleteException(Long id) {
        ScheduleException scheduleException = exceptions.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Исключение не найдено"));
        exceptions.delete(scheduleException);
    }

    @Transactional(readOnly = true)
    public List<AvailableSlotResponse> availableSlots(
            Long masterId, LocalDate date, Integer durationMinutes) {
        Master master = getMaster(masterId);
        if (!master.isActive()) {
            throw new IllegalArgumentException("Мастер не активен");
        }
        if (durationMinutes == null || durationMinutes <= 0) {
            throw new IllegalArgumentException("Продолжительность должна быть больше нуля");
        }

        Optional<ScheduleException> exception =
                exceptions.findByMasterIdAndExceptionDate(masterId, date);
        if (exception.isPresent() && !exception.get().isWorking()) {
            return List.of();
        }

        LocalTime start;
        LocalTime end;
        List<ScheduleBreak> dayBreaks;
        if (exception.isPresent()) {
            start = exception.get().getStartTime();
            end = exception.get().getEndTime();
            dayBreaks = List.of();
        } else {
            Short javaDay = (short) (date.getDayOfWeek().getValue());
            Schedule schedule = schedules
                    .findByMasterIdAndDayOfWeekAndActiveTrue(masterId, javaDay)
                    .orElse(null);
            if (schedule == null) {
                return List.of();
            }
            start = schedule.getStartTime();
            end = schedule.getEndTime();
            dayBreaks = breaks.findByScheduleId(schedule.getId());
        }
        if (start == null || end == null) {
            return List.of();
        }

        List<AvailableSlotResponse> result = new ArrayList<>();
        Instant windowStart = date.atTime(start).atZone(studioZone).toInstant();
        Instant windowEnd = date.atTime(end).atZone(studioZone).toInstant();
        Instant cursor = windowStart;

        while (!cursor.plusSeconds(durationMinutes * 60L).isAfter(windowEnd)) {
            Instant candidateEnd = cursor.plusSeconds(durationMinutes * 60L);
            Instant slotStart = cursor;
            boolean blockedByBreak = dayBreaks.stream().anyMatch(dayBreak -> {
                Instant breakStart = date.atTime(dayBreak.getStartTime()).atZone(studioZone).toInstant();
                Instant breakEnd = date.atTime(dayBreak.getEndTime()).atZone(studioZone).toInstant();
                return slotStart.isBefore(breakEnd) && candidateEnd.isAfter(breakStart);
            });
            boolean conflict = appointments.findOverlapping(
                    masterId,
                    cursor,
                    candidateEnd,
                    activeStatuses()).size() > 0;
            boolean past = cursor.isBefore(Instant.now());

            if (!blockedByBreak && !conflict && !past) {
                result.add(new AvailableSlotResponse(cursor, candidateEnd));
            }
            cursor = cursor.plusSeconds(30 * 60L);
        }
        return result;
    }

    private void validateSchedule(
            LocalTime start,
            LocalTime end,
            List<ScheduleBreakRequest> breakRequests) {
        if (start == null || end == null || !start.isBefore(end)) {
            throw new IllegalArgumentException("Время начала должно быть раньше времени окончания");
        }
        for (ScheduleBreakRequest request : breakRequests == null ? List.<ScheduleBreakRequest>of() : breakRequests) {
            if (request.startTime() == null || request.endTime() == null
                    || !request.startTime().isBefore(request.endTime())
                    || request.startTime().isBefore(start)
                    || request.endTime().isAfter(end)) {
                throw new IllegalArgumentException("Некорректный перерыв расписания");
            }
            for (ScheduleBreakRequest other : breakRequests) {
                if (other != request
                        && request.startTime().isBefore(other.endTime())
                        && request.endTime().isAfter(other.startTime())) {
                    throw new IllegalArgumentException("Перерывы не должны пересекаться");
                }
            }
        }
    }

    private void saveBreaks(Schedule schedule, List<ScheduleBreakRequest> requests) {
        if (requests == null) {
            return;
        }
        for (ScheduleBreakRequest request : requests) {
            ScheduleBreak dayBreak = new ScheduleBreak();
            dayBreak.setSchedule(schedule);
            dayBreak.setStartTime(request.startTime());
            dayBreak.setEndTime(request.endTime());
            breaks.save(dayBreak);
        }
    }

    private ScheduleResponse toResponse(Schedule schedule) {
        List<ScheduleBreakResponse> breakResponses = breaks.findByScheduleId(schedule.getId())
                .stream()
                .map(dayBreak -> new ScheduleBreakResponse(
                        dayBreak.getId(), dayBreak.getStartTime(), dayBreak.getEndTime()))
                .toList();
        return new ScheduleResponse(
                schedule.getId(),
                schedule.getMaster().getId(),
                schedule.getDayOfWeek(),
                schedule.getStartTime(),
                schedule.getEndTime(),
                schedule.isActive(),
                breakResponses);
    }

    private Master getMaster(Long id) {
        return masters.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Мастер не найден"));
    }

    private static Collection<AppointmentStatus> activeStatuses() {
        return List.of(
                AppointmentStatus.PENDING,
                AppointmentStatus.CONFIRMED,
                AppointmentStatus.COMPLETED);
    }
}
