package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class RecentDealSummary {
    private Long id;
    private String title;
    private String contactName;
    private PipelineStage stage;
    private BigDecimal amount;
    private String currency;
    private LocalDate closingDate;
}
