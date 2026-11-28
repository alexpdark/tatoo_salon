package com.tattoo.studio.mapper;

import com.tattoo.studio.dto.master.MasterResponse;
import com.tattoo.studio.entity.Master;
import org.springframework.stereotype.Component;

@Component
public class MasterMapper {
    public MasterResponse toResponse(Master master) {
        return new MasterResponse(
                master.getId(),
                master.getFirstName(),
                master.getLastName(),
                master.getDescription(),
                master.getSpecialization(),
                master.getExperienceYears(),
                master.getPhotoUrl(),
                master.getPhone(),
                master.getEmail(),
                master.isActive());
    }
}
