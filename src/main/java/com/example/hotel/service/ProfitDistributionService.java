package com.example.hotel.service;

import com.example.hotel.entity.ProfitDistribution;

import java.time.LocalDate;
import java.util.List;

public interface ProfitDistributionService {
    ProfitDistribution calculateAndSaveDistribution(String period, LocalDate startDate, LocalDate endDate);
    List<ProfitDistribution> getAllDistributions();
    ProfitDistribution getDistributionById(Long id);
    List<ProfitDistribution> getDistributionsForInvestor(String investorId);
}
