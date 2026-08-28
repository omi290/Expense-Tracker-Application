package com.spendwise.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
public class DashboardSummaryDto {
    private BigDecimal totalBalance;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private List<TransactionDto> recentTransactions;
    private Map<String, BigDecimal> expenseByCategory;
    private Map<String, BigDecimal> incomeVsExpense; // e.g. "Income" -> 1000, "Expense" -> 500
}
