package com.tattoo.studio.dto.master;

public record PortfolioItemResponse(
        Long id,
        String imageUrl,
        String title,
        String description,
        Integer position
) {
}
