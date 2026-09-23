package com.example.hotel.controller.admin;

import com.example.hotel.dto.RevenueDataDTO;
import com.example.hotel.service.RevenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/revenue")
@RequiredArgsConstructor
public class RevenueAPIController {

    private final RevenueService revenueService;

    @GetMapping("/daily")
    public List<RevenueDataDTO> getDailyRevenue() {
        return revenueService.getDailyRevenue();
    }

    @GetMapping("/monthly")
    public List<RevenueDataDTO> getMonthlyRevenue() {
        return revenueService.getMonthlyRevenue();
    }

    @GetMapping("/by-room-type")
    public List<RevenueDataDTO> getRevenueByRoomType() {
        return revenueService.getRevenueByRoomType();
    }

    @GetMapping("/kpis")
    public Map<String, Object> getDashboardKPIs() {
        return revenueService.getDashboardKPIs();
    }
}
