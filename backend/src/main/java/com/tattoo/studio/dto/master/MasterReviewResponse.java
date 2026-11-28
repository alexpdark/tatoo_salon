package com.tattoo.studio.dto.master;

import java.time.Instant;

public record MasterReviewResponse(
        Long id,
        String clientName,
        Short rating,
        String comment,
        String workImageUrl,
        Instant createdAt
) {
}
