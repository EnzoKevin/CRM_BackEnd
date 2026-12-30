package com.crm.MVP.modules.Dashboard.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class DashboardMetrics {
    private RevenueMetric revenue;
    private CountMetric newContacts;
    private PipelineMetric activeDeals;
    private ConversionMetric conversionRate;
    private ProfitMetric profit;
}
