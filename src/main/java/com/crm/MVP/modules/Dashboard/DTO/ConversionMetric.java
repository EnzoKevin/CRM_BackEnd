package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ConversionMetric {
    private BigDecimal rate;
    private BigDecimal previousRate;
    private BigDecimal changeInPercentagePoints;
    private BigDecimal industryBenchmark;
    private Long numerator;
    private Long denominator;
    private String measurementPeriod;
}
