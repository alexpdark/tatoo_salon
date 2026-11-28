package com.tattoo.studio.mapper;

import com.tattoo.studio.dto.appointment.AppointmentResponse;
import com.tattoo.studio.entity.Appointment;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {
    public AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getUser().getId(),
                appointment.getUser().getFirstName() + " " + appointment.getUser().getLastName(),
                appointment.getUser().getEmail(),
                appointment.getUser().getPhone(),
                appointment.getMaster().getId(),
                appointment.getMaster().getFirstName() + " " + appointment.getMaster().getLastName(),
                appointment.getService().getId(),
                appointment.getService().getName(),
                appointment.getStartAt(),
                appointment.getEndAt(),
                appointment.getPrice(),
                appointment.getStatus(),
                appointment.getComment(),
                appointment.getCreatedAt());
    }
}
