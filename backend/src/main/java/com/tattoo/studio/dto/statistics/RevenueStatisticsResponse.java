package com.tattoo.studio.dto.statistics;

import java.math.BigDecimal;

public record RevenueStatisticsResponse(
        String from,
        String to,
        BigDecimal revenue
) {
}
