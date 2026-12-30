package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ProfitMetric {
    private BigDecimal revenue;
    private BigDecimal costs;
    private BigDecimal expenses;
    private BigDecimal profit;
    private BigDecimal margin;
    private Boolean available;
}
