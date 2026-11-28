package com.tattoo.studio.controller;

import com.tattoo.studio.dto.appointment.*;
import com.tattoo.studio.entity.Role;
import com.tattoo.studio.entity.User;
import com.tattoo.studio.repository.UserRepository;
import com.tattoo.studio.repository.MasterRepository;
import com.tattoo.studio.security.UserPrincipal;
import com.tattoo.studio.service.AppointmentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/appointments")
@Tag(name = "Appointments")
@SecurityRequirement(name = "bearerAuth")
public class AppointmentController {
    private final AppointmentService appointments;
    private final UserRepository users;
    private final MasterRepository masters;

    public AppointmentController(
            AppointmentService appointments,
            UserRepository users,
            MasterRepository masters) {
        this.appointments = appointments;
        this.users = users;
        this.masters = masters;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponse create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody AppointmentCreateRequest request) {
        boolean admin = principal.role() == Role.ADMIN;
        return appointments.createForUser(
                request,
                new AppointmentService.UserPrincipalView(principal.id(), admin));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<AppointmentResponse> findAll(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return appointments.findAll(pageable);
    }

    @GetMapping("/my")
    public Page<AppointmentResponse> findMy(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20, sort = "startAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        if (principal.role() == Role.TATTOO_MASTER) {
            var master = masters.findByUserId(principal.id())
                    .orElseThrow(() -> new EntityNotFoundException("Аккаунт мастера не связан с карточкой"));
            return appointments.findForMaster(master.getId(), pageable);
        }
        return appointments.findMy(principal.id(), pageable);
    }

    @GetMapping("/{id}")
    public AppointmentResponse findById(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        return appointments.findById(
                id,
                principal.id(),
                principal.role() == Role.ADMIN);
    }

    @PutMapping("/{id}")
    public AppointmentResponse update(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody AppointmentUpdateRequest request) {
        return appointments.update(
                id,
                request,
                principal.id(),
                principal.role() == Role.ADMIN);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public AppointmentResponse changeStatus(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id,
            @Valid @RequestBody AppointmentStatusRequest request) {
        User changedBy = users.findById(principal.id())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        return appointments.changeStatus(id, request, changedBy);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable Long id) {
        User changedBy = users.findById(principal.id())
                .orElseThrow(() -> new EntityNotFoundException("Пользователь не найден"));
        appointments.cancel(
                id,
                principal.id(),
                principal.role() == Role.ADMIN,
                changedBy);
    }
}
