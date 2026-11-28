package com.tattoo.studio.dto.service;

import java.math.BigDecimal;

public record ServiceResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer durationMinutes,
        String imageUrl,
        boolean active
) {
}
