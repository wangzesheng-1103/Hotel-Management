package com.hotel.controller;

import com.hotel.dto.Result;
import com.hotel.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;
    
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getDashboardStatistics() {
        return Result.success(dashboardService.getDashboardStatistics());
    }
}

