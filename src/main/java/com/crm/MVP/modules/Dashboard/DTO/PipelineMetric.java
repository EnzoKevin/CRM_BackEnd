package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PipelineMetric {
    private Long dealCount;
    private BigDecimal totalAmount;
    private BigDecimal percentageChange;
}
