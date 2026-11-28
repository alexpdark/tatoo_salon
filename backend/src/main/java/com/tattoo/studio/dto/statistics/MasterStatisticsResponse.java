package com.tattoo.studio.dto.statistics;

import java.util.List;

public record MasterStatisticsResponse(
        List<MasterWorkload> masters
) {
    public record MasterWorkload(Long masterId, String masterName, long appointments) {}
}
