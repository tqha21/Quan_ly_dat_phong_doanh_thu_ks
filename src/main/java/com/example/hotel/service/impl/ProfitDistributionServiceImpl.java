package com.example.hotel.service.impl;

import com.example.hotel.entity.*;
import com.example.hotel.repository.*;
import com.example.hotel.service.ProfitDistributionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProfitDistributionServiceImpl implements ProfitDistributionService {

    private final ProfitDistributionRepository distributionRepository;
    private final ExpenseRepository expenseRepository;
    private final PaymentRepository paymentRepository;
    private final InvestmentShareRepository shareRepository;

    @Override
    @Transactional
    public ProfitDistribution calculateAndSaveDistribution(String period, LocalDate startDate, LocalDate endDate) {
        // 1. Calculate Total Expense
        List<Expense> expenses = expenseRepository.findAll().stream()
                .filter(e -> !e.getExpenseDate().isBefore(startDate) && !e.getExpenseDate().isAfter(endDate))
                .collect(Collectors.toList());
        
        double totalExpense = expenses.stream().mapToDouble(Expense::getAmount).sum();

        // 2. Calculate Total Revenue
        List<Payment> payments = paymentRepository.findAll().stream()
                .filter(p -> "COMPLETED".equals(p.getPaymentStatus()) || "PAID".equals(p.getPaymentStatus()))
                .filter(p -> p.getPaidAt() != null && !p.getPaidAt().toLocalDate().isBefore(startDate) && !p.getPaidAt().toLocalDate().isAfter(endDate))
                .collect(Collectors.toList());

        double totalRevenue = payments.stream().map(Payment::getAmount).mapToDouble(BigDecimal::doubleValue).sum();

        // 3. Net Profit
        double netProfit = totalRevenue - totalExpense;

        // 4. Create Distribution Record
        ProfitDistribution distribution = ProfitDistribution.builder()
                .period(period)
                .totalRevenue(totalRevenue)
                .totalExpense(totalExpense)
                .netProfit(netProfit)
                .status("PENDING")
                .build();
        
        distribution = distributionRepository.save(distribution);

        // 5. Get Active Shares and Distribute
        List<InvestmentShare> activeShares = shareRepository.findAll().stream()
                .filter(s -> "ACTIVE".equals(s.getStatus()))
                .collect(Collectors.toList());

        List<ProfitDistributionDetail> details = new ArrayList<>();
        for (InvestmentShare share : activeShares) {
            double amountDistributed = 0.0;
            if (netProfit > 0) {
                amountDistributed = netProfit * (share.getPercentage() / 100.0);
            }
            
            ProfitDistributionDetail detail = ProfitDistributionDetail.builder()
                    .distribution(distribution)
                    .investor(share.getUser())
                    .percentageApplied(share.getPercentage())
                    .amountDistributed(amountDistributed)
                    .build();
            details.add(detail);
        }
        
        distribution.setDetails(details);
        return distributionRepository.save(distribution);
    }

    @Override
    public List<ProfitDistribution> getAllDistributions() {
        return distributionRepository.findAll();
    }

    @Override
    public ProfitDistribution getDistributionById(Long id) {
        return distributionRepository.findById(id).orElse(null);
    }

    @Override
    public List<ProfitDistribution> getDistributionsForInvestor(String investorId) {
        List<ProfitDistribution> all = distributionRepository.findAll();
        // Filter those that have details for this investor
        return all.stream()
                .filter(d -> d.getDetails().stream().anyMatch(detail -> detail.getInvestor().getId().equals(investorId)))
                .collect(Collectors.toList());
    }
}
