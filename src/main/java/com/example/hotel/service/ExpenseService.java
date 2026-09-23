package com.example.hotel.service;

import com.example.hotel.entity.Expense;
import com.example.hotel.entity.ExpenseCategory;

import java.util.List;
import java.util.Optional;

public interface ExpenseService {
    List<Expense> getAllExpenses();
    Optional<Expense> getExpenseById(Long id);
    Expense saveExpense(Expense expense);
    void deleteExpense(Long id);

    List<ExpenseCategory> getAllCategories();
}
