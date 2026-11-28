package com.tattoo.studio.service;

import com.tattoo.studio.dto.appointment.*;
import com.tattoo.studio.entity.*;
import com.tattoo.studio.mapper.AppointmentMapper;
import com.tattoo.studio.repository.*;
import jakarta.persistence.EntityNotFoundException;
import java.time.*;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final AppointmentStatusHistoryRepository history;
    private final MasterRepository masters;
    private final TattooServiceRepository services;
    private final UserRepository users;
    private final ScheduleRepository schedules;
    private final ScheduleBreakRepository breaks;
    private final ScheduleExceptionRepository exceptions;
    private final AppointmentMapper mapper;
    private final ZoneId studioZone;

    public AppointmentService(
            AppointmentRepository appointments,
            AppointmentStatusHistoryRepository history,
            MasterRepository masters,
            TattooServiceRepository services,
            UserRepository users,
            ScheduleRepository schedules,
            ScheduleBreakRepository breaks,
            ScheduleExceptionRepository exceptions,
            AppointmentMapper mapper,
            @Value("${app.studio.time-zone:Europe/Moscow}") String zone) {
        this.appointments = appointments;
        this.history = history;
        this.masters = masters;
        this.services = services;
        this.users = users;
        this.schedules = schedules;
        this.breaks = breaks;
        this.exceptions = exceptions;
        this.mapper = mapper;
        this.studioZone = ZoneId.of(zone);
    }

    @Transactional
    public AppointmentResponse createForUser(AppointmentCreateRequest request, UserPrincipalView principal) {
        if (principal.admin() && request.userId() == null) {
            throw new IllegalArgumentException("Для записи от имени клиента указан userId");
        }
        Long userId = principal.admin() && request.userId() != null
                ? request.userId()
                : principal.id();
        if (principal.admin()) {
            User requestedUser = users.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
            if (requestedUser.getRole() != Role.USER) {
                throw new IllegalArgumentException(
                        "Запись от имени администратора доступна только для клиента");
            }
        }
        return create(request.masterId(), request.serviceId(), request.startAt(),
                request.comment(), userId, request.additionalServiceIds());
    }

    @Transactional
    public AppointmentResponse create(
            Long masterId,
            Long serviceId,
            Instant startAt,
            String comment,
            Long userId) {
        return create(masterId, serviceId, startAt, comment, userId, List.of());
    }

    @Transactional
    public AppointmentResponse create(
            Long masterId,
            Long serviceId,
            Instant startAt,
            String comment,
            Long userId,
            List<Long> additionalServiceIds) {
        if (!startAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("Запись нельзя создать на прошедшее время");
        }

        User user = users.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        if (!user.isActive()) {
            throw new IllegalArgumentException("Аккаунт пользователя деактивирован");
        }

        // Serializes all booking operations for this master.
        Master master = masters.findByIdForUpdate(masterId)
                .orElseThrow(() -> new EntityNotFoundException("Мастер не найден"));
        if (!master.isActive()) {
            throw new IllegalArgumentException("Мастер не активен");
        }

        TattooService service = services.findById(serviceId)
                .orElseThrow(() -> new EntityNotFoundException("Услуга не найдена"));
        if (!service.isActive()) {
            throw new IllegalArgumentException("Услуга не активна");
        }

        int totalDurationMinutes = service.getDurationMinutes();
        BigDecimal totalPrice = service.getPrice();
        if (additionalServiceIds != null) {
            for (Long additionalId : additionalServiceIds.stream().distinct().toList()) {
                if (additionalId == null || additionalId.equals(serviceId)) {
                    continue;
                }
                TattooService additional = services.findById(additionalId)
                        .orElseThrow(() -> new EntityNotFoundException(
                                "Дополнительная услуга не найдена"));
                if (!additional.isActive()) {
                    throw new IllegalArgumentException("Дополнительная услуга не активна");
                }
                totalDurationMinutes += additional.getDurationMinutes();
                totalPrice = totalPrice.add(additional.getPrice());
            }
        }

        Instant endAt = startAt.plusSeconds(totalDurationMinutes * 60L);
        validateWorkingTime(master.getId(), startAt, endAt);

        if (!appointments.findOverlapping(
                master.getId(),
                startAt,
                endAt,
                activeStatuses()).isEmpty()) {
            throw new IllegalArgumentException("Выбранное время уже занято");
        }

        Appointment appointment = new Appointment();
        appointment.setUser(user);
        appointment.setMaster(master);
        appointment.setService(service);
        appointment.setStartAt(startAt);
        appointment.setEndAt(endAt);
        appointment.setPrice(totalPrice);
        appointment.setStatus(AppointmentStatus.PENDING);
        appointment.setComment(comment);
        appointment = appointments.saveAndFlush(appointment);

        addHistory(appointment, user, null, AppointmentStatus.PENDING,
                "Запись создана");
        return mapper.toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> findAll(Pageable pageable) {
        return appointments.findAll(pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> findMy(Long userId, Pageable pageable) {
        return appointments.findByUserId(userId, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<AppointmentResponse> findForMaster(Long masterId, Pageable pageable) {
        return appointments.findByMasterId(masterId, pageable).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public AppointmentResponse findById(Long id, Long principalId, boolean admin) {
        Appointment appointment = getAppointment(id);
        if (!admin && !appointment.getUser().getId().equals(principalId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Нет доступа к чужой записи");
        }
        return mapper.toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse update(
            Long id,
            AppointmentUpdateRequest request,
            Long principalId,
            boolean admin) {
        Appointment appointment = getAppointment(id);
        if (!admin && !appointment.getUser().getId().equals(principalId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Нельзя изменять чужую запись");
        }
        if (!admin && appointment.getStatus() != AppointmentStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Редактирование разрешено только для записи в статусе PENDING");
        }

        Master master = masters.findByIdForUpdate(request.masterId())
                .orElseThrow(() -> new EntityNotFoundException("Мастер не найден"));
        if (!master.isActive()) {
            throw new IllegalArgumentException("Мастер не активен");
        }
        TattooService service = services.findById(request.serviceId())
                .orElseThrow(() -> new EntityNotFoundException("Услуга не найдена"));
        if (!service.isActive()) {
            throw new IllegalArgumentException("Услуга не активна");
        }
        if (!request.startAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Запись нельзя перенести на прошедшее время");
        }
        Instant endAt = request.startAt()
                .plusSeconds(service.getDurationMinutes() * 60L);
        validateWorkingTime(master.getId(), request.startAt(), endAt);

        if (!appointments.findOverlappingExcluding(
                master.getId(),
                id,
                request.startAt(),
                endAt,
                activeStatuses()).isEmpty()) {
            throw new IllegalArgumentException("Выбранное время уже занято");
        }

        appointment.setMaster(master);
        appointment.setService(service);
        appointment.setStartAt(request.startAt());
        appointment.setEndAt(endAt);
        appointment.setPrice(service.getPrice());
        appointment.setComment(request.comment());
        return mapper.toResponse(appointments.saveAndFlush(appointment));
    }

    @Transactional
    public AppointmentResponse changeStatus(
            Long id,
            AppointmentStatusRequest request,
            User changedBy) {
        Appointment appointment = getAppointment(id);
        AppointmentStatus from = appointment.getStatus();
        AppointmentStatus to = request.status();
        if (!isStatusTransitionAllowed(from, to)) {
            throw new IllegalArgumentException(
                    "Недопустимый переход статуса: " + from + " -> " + to);
        }
        appointment.setStatus(to);
        appointments.save(appointment);
        addHistory(appointment, changedBy, from, to,
                request.comment() == null ? "Статус изменён" : request.comment());
        return mapper.toResponse(appointment);
    }

    @Transactional
    public void cancel(Long id, Long principalId, boolean admin, User changedBy) {
        Appointment appointment = getAppointment(id);
        if (!admin && !appointment.getUser().getId().equals(principalId)) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Нельзя отменять чужую запись");
        }
        if (!admin
                && appointment.getStatus() != AppointmentStatus.PENDING
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Клиент может отменить только PENDING или CONFIRMED запись");
        }
        if (appointment.getStatus() == AppointmentStatus.CANCELLED
                || appointment.getStatus() == AppointmentStatus.REJECTED
                || appointment.getStatus() == AppointmentStatus.COMPLETED) {
            throw new IllegalArgumentException("Запись уже завершена или отменена");
        }
        AppointmentStatus from = appointment.getStatus();
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointments.save(appointment);
        addHistory(appointment, changedBy, from, AppointmentStatus.CANCELLED,
                "Запись отменена");
    }

    private void validateWorkingTime(Long masterId, Instant startAt, Instant endAt) {
        ZonedDateTime start = startAt.atZone(studioZone);
        ZonedDateTime end = endAt.atZone(studioZone);
        if (!LocalDate.ofInstant(startAt, studioZone).equals(LocalDate.ofInstant(endAt, studioZone))) {
            throw new IllegalArgumentException("Запись должна находиться в пределах одного рабочего дня");
        }

        LocalDate date = start.toLocalDate();
        Optional<ScheduleException> exception =
                exceptions.findByMasterIdAndExceptionDate(masterId, date);
        LocalTime workStart;
        LocalTime workEnd;
        List<ScheduleBreak> dayBreaks;

        if (exception.isPresent()) {
            if (!exception.get().isWorking()) {
                throw new IllegalArgumentException("Мастер не работает в эту дату");
            }
            workStart = exception.get().getStartTime();
            workEnd = exception.get().getEndTime();
            dayBreaks = List.of();
        } else {
            Short dayOfWeek = (short) date.getDayOfWeek().getValue();
            Schedule schedule = schedules
                    .findByMasterIdAndDayOfWeekAndActiveTrue(masterId, dayOfWeek)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Мастер не работает в выбранный день"));
            workStart = schedule.getStartTime();
            workEnd = schedule.getEndTime();
            dayBreaks = breaks.findByScheduleId(schedule.getId());
        }

        LocalTime selectedStart = start.toLocalTime();
        LocalTime selectedEnd = end.toLocalTime();
        if (selectedStart.isBefore(workStart) || selectedEnd.isAfter(workEnd)) {
            throw new IllegalArgumentException("Выбранное время вне рабочего расписания");
        }
        for (ScheduleBreak dayBreak : dayBreaks) {
            if (selectedStart.isBefore(dayBreak.getEndTime())
                    && selectedEnd.isAfter(dayBreak.getStartTime())) {
                throw new IllegalArgumentException("Выбранное время пересекает перерыв");
            }
        }
    }

    private boolean isStatusTransitionAllowed(
            AppointmentStatus from,
            AppointmentStatus to) {
        return switch (from) {
            case PENDING -> to == AppointmentStatus.CONFIRMED
                    || to == AppointmentStatus.REJECTED
                    || to == AppointmentStatus.CANCELLED;
            case CONFIRMED -> to == AppointmentStatus.COMPLETED
                    || to == AppointmentStatus.CANCELLED;
            default -> false;
        };
    }

    private void addHistory(
            Appointment appointment,
            User changedBy,
            AppointmentStatus oldStatus,
            AppointmentStatus newStatus,
            String comment) {
        AppointmentStatusHistory item = new AppointmentStatusHistory();
        item.setAppointment(appointment);
        item.setChangedBy(changedBy);
        item.setOldStatus(oldStatus);
        item.setNewStatus(newStatus);
        item.setComment(comment);
        history.save(item);
    }

    private Appointment getAppointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Запись не найдена"));
    }

    private static Collection<AppointmentStatus> activeStatuses() {
        return List.of(
                AppointmentStatus.PENDING,
                AppointmentStatus.CONFIRMED,
                AppointmentStatus.COMPLETED);
    }

    public record UserPrincipalView(Long id, boolean admin) {
    }
}
