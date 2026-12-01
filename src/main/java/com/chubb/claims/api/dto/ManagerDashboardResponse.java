package com.chubb.claims.api.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ManagerDashboardResponse(long totalClaims, long openClaims, long approvedClaims,
        long rejectedClaims, BigDecimal estimatedExposure, Map<String, Long> workloadByOfficer,
        Map<String, Long> claimsByMarket)
{

}
