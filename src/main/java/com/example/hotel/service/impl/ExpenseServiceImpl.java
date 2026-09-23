package com.example.hotel.service.impl;

import com.example.hotel.entity.Expense;
import com.example.hotel.entity.ExpenseCategory;
import com.example.hotel.repository.ExpenseCategoryRepository;
import com.example.hotel.repository.ExpenseRepository;
import com.example.hotel.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository expenseCategoryRepository;

    @Override
    public List<Expense> getAllExpenses() {
        return expenseRepository.findAll();
    }

    @Override
    public Optional<Expense> getExpenseById(Long id) {
        return expenseRepository.findById(id);
    }

    @Override
    public Expense saveExpense(Expense expense) {
        return expenseRepository.save(expense);
    }

    @Override
    public void deleteExpense(Long id) {
        expenseRepository.deleteById(id);
    }

    @Override
    public List<ExpenseCategory> getAllCategories() {
        return expenseCategoryRepository.findAll();
    }
}
