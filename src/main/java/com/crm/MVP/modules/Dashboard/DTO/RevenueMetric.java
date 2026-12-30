package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RevenueMetric {
    private BigDecimal currentAmount;
    private BigDecimal targetAmount;
    private BigDecimal previousPeriodAmount;
    private BigDecimal percentageChange;
    private String currency;
}
