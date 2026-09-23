package com.example.hotel.controller.investor;

import com.example.hotel.entity.ProfitDistribution;
import com.example.hotel.security.CustomUserDetails;
import com.example.hotel.service.ProfitDistributionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/investor")
@RequiredArgsConstructor
public class InvestorController {

    private final ProfitDistributionService profitDistributionService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        // Cổ đông hoặc Admin đều vào được. Nếu là Admin, có thể xem toàn bộ hoặc có nút chia lợi nhuận.
        boolean isAdmin = userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        model.addAttribute("isAdmin", isAdmin);

        if (isAdmin) {
            model.addAttribute("distributions", profitDistributionService.getAllDistributions());
        } else {
            model.addAttribute("distributions", profitDistributionService.getDistributionsForInvestor(userDetails.getId()));
        }

        return "investor/dashboard";
    }

    // Action cho Admin để chạy logic chia lợi nhuận
    @PostMapping("/calculate")
    public String calculateProfit(@RequestParam String period, 
                                  @RequestParam String startDate, 
                                  @RequestParam String endDate,
                                  RedirectAttributes redirectAttributes) {
        try {
            LocalDate start = LocalDate.parse(startDate);
            LocalDate end = LocalDate.parse(endDate);
            profitDistributionService.calculateAndSaveDistribution(period, start, end);
            redirectAttributes.addFlashAttribute("successMessage", "Đã chốt doanh thu và chia lợi nhuận cho kỳ: " + period);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/investor/dashboard";
    }
}
