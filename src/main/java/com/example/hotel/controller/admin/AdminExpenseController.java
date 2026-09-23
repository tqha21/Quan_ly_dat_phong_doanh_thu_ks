package com.example.hotel.controller.admin;

import com.example.hotel.entity.Expense;
import com.example.hotel.entity.User;
import com.example.hotel.security.CustomUserDetails;
import com.example.hotel.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/expenses")
@RequiredArgsConstructor
public class AdminExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public String listExpenses(Model model) {
        model.addAttribute("expenses", expenseService.getAllExpenses());
        return "admin/expenses/index";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("expense", new Expense());
        model.addAttribute("categories", expenseService.getAllCategories());
        return "admin/expenses/form";
    }

    @PostMapping("/create")
    public String createExpense(@ModelAttribute Expense expense, 
                                @AuthenticationPrincipal CustomUserDetails userDetails,
                                RedirectAttributes redirectAttributes) {
        try {
            // Assign created by user
            User currentUser = new User();
            currentUser.setId(userDetails.getId());
            expense.setCreatedBy(currentUser);
            
            if(expense.getExpenseDate() == null) {
                expense.setExpenseDate(LocalDate.now());
            }

            expenseService.saveExpense(expense);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm chi phí thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/expenses";
    }
    
    @PostMapping("/delete/{id}")
    public String deleteExpense(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            expenseService.deleteExpense(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa chi phí thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/admin/expenses";
    }
}
