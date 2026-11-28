package com.tattoo.studio.dto.master;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PortfolioItemRequest(
        @NotBlank @Size(max = 1024) String imageUrl,
        @Size(max = 255) String title,
        @Size(max = 4000) String description,
        @Min(0) Integer position
) {
}
