package com.crm.MVP.modules.Dashboard.Controller;

import com.crm.MVP.modules.Dashboard.DTO.DashboardRequestDTO;
import com.crm.MVP.modules.Dashboard.DTO.DashboardResponse;
import com.crm.MVP.modules.Dashboard.Mapper.DashboardMapper;
import com.crm.MVP.modules.Dashboard.Service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final DashboardMapper dashboardMapper;

    public DashboardController(DashboardService dashboardService, DashboardMapper dashboardMapper) {
        this.dashboardService = dashboardService;
        this.dashboardMapper = dashboardMapper;
    }

    @GetMapping
    public DashboardResponse getCurrent() {
        return dashboardMapper.toResponseDTO(dashboardService.getCurrent());
    }

    @PutMapping
    public DashboardResponse save(@RequestBody DashboardRequestDTO request) {
        return dashboardMapper.toResponseDTO(dashboardService.save(request));
    }
}
