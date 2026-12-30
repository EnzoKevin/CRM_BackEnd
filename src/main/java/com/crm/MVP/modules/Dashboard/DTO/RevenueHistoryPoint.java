package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import java.time.YearMonth;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RevenueHistoryPoint {
    private YearMonth period;
    private BigDecimal revenue;
    private BigDecimal target;
}
