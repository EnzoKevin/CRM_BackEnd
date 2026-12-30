package com.crm.MVP.modules.Dashboard.DTO;

import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DashboardResponse {
    private String period;
    private DashboardMetrics metrics;
    private List<RevenueHistoryPoint> revenueHistory;
    private List<PipelineStageSummary> pipelineByStage;
    private List<RecentDealSummary> recentDeals;
    private Instant generatedAt;
}
