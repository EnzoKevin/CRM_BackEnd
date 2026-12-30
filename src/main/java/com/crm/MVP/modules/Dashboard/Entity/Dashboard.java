package com.crm.MVP.modules.Dashboard.Entity;

import com.crm.MVP.modules.Dashboard.DTO.DashboardMetrics;
import com.crm.MVP.modules.Dashboard.DTO.PipelineStageSummary;
import com.crm.MVP.modules.Dashboard.DTO.RecentDealSummary;
import com.crm.MVP.modules.Dashboard.DTO.RevenueHistoryPoint;
import java.time.Instant;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Dashboard {

    private String id;
    private String period;
    private DashboardMetrics metrics;
    private List<RevenueHistoryPoint> revenueHistory;
    private List<PipelineStageSummary> pipelineByStage;
    private List<RecentDealSummary> recentDeals;
    private Instant generatedAt;
}
