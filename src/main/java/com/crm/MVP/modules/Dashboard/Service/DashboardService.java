package com.crm.MVP.modules.Dashboard.Service;

import com.crm.MVP.modules.Dashboard.DTO.DashboardRequestDTO;
import com.crm.MVP.modules.Dashboard.DTO.CountMetric;
import com.crm.MVP.modules.Dashboard.DTO.ConversionMetric;
import com.crm.MVP.modules.Dashboard.DTO.DashboardMetrics;
import com.crm.MVP.modules.Dashboard.DTO.RevenueMetric;
import com.crm.MVP.modules.Dashboard.Entity.Dashboard;
import com.crm.MVP.modules.Dashboard.Mapper.DashboardMapper;
import com.crm.MVP.modules.Dashboard.Repository.DashboardRepository;
import java.time.Instant;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;
    private final DashboardMapper dashboardMapper;

    public DashboardService(DashboardRepository dashboardRepository, DashboardMapper dashboardMapper) {
        this.dashboardRepository = dashboardRepository;
        this.dashboardMapper = dashboardMapper;
    }

    public Dashboard getCurrent() {
        return dashboardRepository.findCurrent()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dashboard não encontrado"));
    }

    public Dashboard save(DashboardRequestDTO request) {
        calculateTrends(request.getMetrics());
        Dashboard dashboard = dashboardMapper.toEntity(request);
        dashboard.setGeneratedAt(Instant.now());
        return dashboardRepository.save(dashboard);
    }

    private void calculateTrends(DashboardMetrics metrics) {
        if (metrics == null) {
            return;
        }

        RevenueMetric revenue = metrics.getRevenue();
        if (revenue != null && revenue.getCurrentAmount() != null && revenue.getPreviousPeriodAmount() != null) {
            revenue.setPercentageChange(percentChange(revenue.getCurrentAmount(), revenue.getPreviousPeriodAmount()));
        }

        CountMetric contacts = metrics.getNewContacts();
        if (contacts != null && contacts.getCurrentCount() != null && contacts.getPreviousCount() != null) {
            contacts.setPercentageChange(percentChange(
                    BigDecimal.valueOf(contacts.getCurrentCount()),
                    BigDecimal.valueOf(contacts.getPreviousCount())));
        }

        ConversionMetric conversion = metrics.getConversionRate();
        if (conversion != null && conversion.getRate() != null && conversion.getPreviousRate() != null) {
            conversion.setChangeInPercentagePoints(
                    conversion.getRate().subtract(conversion.getPreviousRate()));
        }
    }

    private BigDecimal percentChange(BigDecimal current, BigDecimal previous) {
        if (previous.signum() == 0) {
            return null;
        }
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous.abs(), 2, RoundingMode.HALF_UP);
    }
}
