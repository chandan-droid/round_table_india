package com.devdroid.rti_backend_server.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDTO {
    private Long totalEvents;
    private Long totalMembers;
    private Long totalCheckIns;
    private Long totalRevenue;
    private Long activeEvents;
    private Long pendingPayments;
}

