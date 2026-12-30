package com.crm.MVP.modules.Dashboard.DTO;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PipelineStageSummary {
    private PipelineStage stage;
    private String label;
    private Long count;
    private BigDecimal amount;
}
