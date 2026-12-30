package com.crm.MVP.modules.Dashboard.Mapper;

import com.crm.MVP.modules.Dashboard.DTO.DashboardRequestDTO;
import com.crm.MVP.modules.Dashboard.DTO.DashboardResponse;
import com.crm.MVP.modules.Dashboard.Entity.Dashboard;
import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
public class DashboardMapper {

    public Dashboard toEntity(DashboardRequestDTO dto) {
        return new Dashboard(
                "current",
                dto.getPeriod(),
                dto.getMetrics(),
                dto.getRevenueHistory(),
                dto.getPipelineByStage(),
                dto.getRecentDeals(),
                Instant.now());
    }

    public DashboardResponse toResponseDTO(Dashboard dashboard) {
        return new DashboardResponse(
                dashboard.getPeriod(),
                dashboard.getMetrics(),
                dashboard.getRevenueHistory(),
                dashboard.getPipelineByStage(),
                dashboard.getRecentDeals(),
                dashboard.getGeneratedAt());
    }
}
