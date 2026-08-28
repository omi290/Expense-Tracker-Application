package com.spendwise.service;

import com.spendwise.dto.DashboardSummaryDto;
import com.spendwise.entity.Transaction;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final TransactionRepository transactionRepository;
    private final UserService userService;
    private final TransactionService transactionService;

    public DashboardSummaryDto getDashboardSummary() {
        User user = userService.getCurrentUser();
        
        // This month's data
        LocalDate startDate = LocalDate.now().withDayOfMonth(1);
        LocalDate endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
        
        BigDecimal totalIncome = transactionRepository.getTotalAmountByUserAndTypeAndDateRange(user.getId(), TransactionType.INCOME, startDate, endDate);
        if (totalIncome == null) totalIncome = BigDecimal.ZERO;
        
        BigDecimal totalExpense = transactionRepository.getTotalAmountByUserAndTypeAndDateRange(user.getId(), TransactionType.EXPENSE, startDate, endDate);
        if (totalExpense == null) totalExpense = BigDecimal.ZERO;
        
        BigDecimal totalBalance = totalIncome.subtract(totalExpense);
        
        List<Transaction> thisMonthTransactions = transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateDesc(user.getId(), startDate, endDate);
        
        Map<String, BigDecimal> expenseByCategory = new HashMap<>();
        for (Transaction t : thisMonthTransactions) {
            if (t.getType() == TransactionType.EXPENSE) {
                String catName = t.getCategory().getName();
                expenseByCategory.put(catName, expenseByCategory.getOrDefault(catName, BigDecimal.ZERO).add(t.getAmount()));
            }
        }
        
        Map<String, BigDecimal> incomeVsExpense = new HashMap<>();
        incomeVsExpense.put("Income", totalIncome);
        incomeVsExpense.put("Expense", totalExpense);
        
        return DashboardSummaryDto.builder()
                .totalBalance(totalBalance)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .recentTransactions(transactionService.getAllTransactions().stream().limit(5).collect(Collectors.toList()))
                .expenseByCategory(expenseByCategory)
                .incomeVsExpense(incomeVsExpense)
                .build();
    }
}
