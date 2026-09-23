package com.example.hotel.service;

import com.example.hotel.dto.RevenueDataDTO;
import java.util.List;
import java.util.Map;

public interface RevenueService {
    List<RevenueDataDTO> getDailyRevenue();
    List<RevenueDataDTO> getMonthlyRevenue();
    List<RevenueDataDTO> getRevenueByRoomType();
    
    Map<String, Object> getDashboardKPIs();
}
