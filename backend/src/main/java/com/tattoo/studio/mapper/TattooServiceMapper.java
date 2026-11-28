package com.tattoo.studio.mapper;

import com.tattoo.studio.dto.service.ServiceResponse;
import com.tattoo.studio.entity.TattooService;
import org.springframework.stereotype.Component;

@Component
public class TattooServiceMapper {
    public ServiceResponse toResponse(TattooService service) {
        return new ServiceResponse(
                service.getId(),
                service.getName(),
                service.getDescription(),
                service.getPrice(),
                service.getDurationMinutes(),
                service.getImageUrl(),
                service.isActive());
    }
}
