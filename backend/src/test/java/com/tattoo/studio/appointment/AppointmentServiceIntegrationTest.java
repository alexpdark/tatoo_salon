package com.tattoo.studio.appointment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tattoo.studio.entity.*;
import com.tattoo.studio.repository.*;
import com.tattoo.studio.service.AppointmentService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class AppointmentServiceIntegrationTest {

    @Autowired
    private AppointmentService appointments;

    @Autowired
    private UserRepository users;

    @Autowired
    private MasterRepository masters;

    @Autowired
    private TattooServiceRepository services;

    @Autowired
    private ScheduleRepository schedules;

    @Autowired
    private AppointmentStatusHistoryRepository statusHistory;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User user;
    private Master master;
    private TattooService service;
    private Instant mondaySlot;

    @BeforeEach
    void setUp() {
        statusHistory.deleteAll();
        appointmentRepository.deleteAll();
        schedules.deleteAll();
        masters.deleteAll();
        services.deleteAll();
        users.deleteAll();

        user = new User();
        user.setEmail("booking-user@example.com");
        user.setPasswordHash(passwordEncoder.encode("Password123"));
        user.setFirstName("Booking");
        user.setLastName("User");
        user.setRole(Role.USER);
        user.setActive(true);
        user = users.save(user);

        master = new Master();
        master.setFirstName("John");
        master.setLastName("Ink");
        master.setActive(true);
        master = masters.save(master);

        service = new TattooService();
        service.setName("Small tattoo");
        service.setPrice(new BigDecimal("3000.00"));
        service.setDurationMinutes(60);
        service.setActive(true);
        service = services.save(service);

        java.time.LocalDate date = java.time.LocalDate.now(ZoneId.of("Europe/Moscow"))
                .plusDays(7)
                .with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.MONDAY));
        Schedule schedule = new Schedule();
        schedule.setMaster(master);
        schedule.setDayOfWeek((short) date.getDayOfWeek().getValue());
        schedule.setStartTime(LocalTime.of(10, 0));
        schedule.setEndTime(LocalTime.of(18, 0));
        schedule.setActive(true);
        schedules.save(schedule);

        mondaySlot = date.atTime(12, 0).atZone(ZoneId.of("Europe/Moscow")).toInstant();
    }

    @Test
    void rejectsPastAndOverlappingAppointments() {
        assertThatThrownBy(() -> appointments.create(
                master.getId(),
                service.getId(),
                Instant.now().minusSeconds(3600),
                "past",
                user.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("прошедшее");

        var first = appointments.create(
                master.getId(),
                service.getId(),
                mondaySlot,
                "first",
                user.getId());
        assertThat(first.price()).isEqualByComparingTo("3000.00");

        assertThatThrownBy(() -> appointments.create(
                master.getId(),
                service.getId(),
                mondaySlot.plusSeconds(30 * 60),
                "overlap",
                user.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("уже занято");
    }

    @Test
    void rejectsOutsideWorkingHours() {
        Instant outside = mondaySlot.minusSeconds(3 * 3600);
        assertThatThrownBy(() -> appointments.create(
                master.getId(),
                service.getId(),
                outside,
                "outside",
                user.getId()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("рабочего расписания");
    }

    @Test
    void rejectsStatusTransitionFromCompleted() {
        var created = appointments.create(
                master.getId(),
                service.getId(),
                mondaySlot,
                "status",
                user.getId());

        appointments.changeStatus(
                created.id(),
                new com.tattoo.studio.dto.appointment.AppointmentStatusRequest(
                        AppointmentStatus.CONFIRMED,
                        "confirm"),
                user);

        appointments.changeStatus(
                created.id(),
                new com.tattoo.studio.dto.appointment.AppointmentStatusRequest(
                        AppointmentStatus.COMPLETED,
                        "complete"),
                user);

        assertThatThrownBy(() -> appointments.changeStatus(
                created.id(),
                new com.tattoo.studio.dto.appointment.AppointmentStatusRequest(
                        AppointmentStatus.CANCELLED,
                        "cancel"),
                user))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsAccessToAnotherUsersAppointment() {
        var created = appointments.create(
                master.getId(),
                service.getId(),
                mondaySlot,
                "private",
                user.getId());

        User other = new User();
        other.setEmail("other-owner@example.com");
        other.setPasswordHash(passwordEncoder.encode("Password123"));
        other.setFirstName("Other");
        other.setLastName("Owner");
        other.setRole(Role.USER);
        other.setActive(true);
        User savedOther = users.save(other);

        assertThatThrownBy(() -> appointments.findById(
                created.id(),
                savedOther.getId(),
                false))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }
}
