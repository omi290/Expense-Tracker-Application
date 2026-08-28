package com.spendwise.service;

import com.spendwise.dto.BudgetDto;
import com.spendwise.entity.Budget;
import com.spendwise.entity.Category;
import com.spendwise.entity.Transaction;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.repository.BudgetRepository;
import com.spendwise.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final UserService userService;

    public List<BudgetDto> getBudgetsForMonthAndYear(int month, int year) {
        User user = userService.getCurrentUser();
        List<Budget> budgets = budgetRepository.findByUserIdAndMonthAndYear(user.getId(), month, year);
        
        return budgets.stream().map(budget -> {
            BudgetDto dto = mapToDto(budget);
            
            // Calculate spent amount
            LocalDate startDate = LocalDate.of(year, month, 1);
            LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
            
            List<Transaction> transactions = transactionRepository.findByUserIdAndCategoryIdOrderByTransactionDateDesc(user.getId(), budget.getCategory().getId())
                    .stream()
                    .filter(t -> !t.getTransactionDate().isBefore(startDate) && !t.getTransactionDate().isAfter(endDate))
                    .collect(Collectors.toList());
                    
            BigDecimal spent = transactions.stream()
                    .map(Transaction::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
                    
            dto.setSpentAmount(spent);
            dto.setRemainingAmount(budget.getAmount().subtract(spent));
            
            if (budget.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                double percentage = spent.divide(budget.getAmount(), 4, RoundingMode.HALF_UP).doubleValue() * 100;
                dto.setPercentageSpent(Math.min(percentage, 100.0)); // Cap at 100% for progress bars, or let it exceed to show overbudget
            } else {
                dto.setPercentageSpent(0);
            }
            
            return dto;
        }).collect(Collectors.toList());
    }

    public BudgetDto createBudget(BudgetDto budgetDto) {
        User user = userService.getCurrentUser();
        Category category = categoryService.getCategoryEntity(budgetDto.getCategoryId());
        
        if (category.getType() != TransactionType.EXPENSE) {
            throw new RuntimeException("Budgets can only be set for EXPENSE categories");
        }
        
        // Check if budget already exists for this category/month/year
        Optional<Budget> existing = budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                user.getId(), category.getId(), budgetDto.getMonth(), budgetDto.getYear());
                
        if (existing.isPresent()) {
            throw new RuntimeException("Budget already exists for this category in the specified month");
        }

        Budget budget = new Budget();
        budget.setAmount(budgetDto.getAmount());
        budget.setMonth(budgetDto.getMonth());
        budget.setYear(budgetDto.getYear());
        budget.setCategory(category);
        budget.setUser(user);

        return mapToDto(budgetRepository.save(budget));
    }

    public void deleteBudget(Long id) {
        User user = userService.getCurrentUser();
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
                
        if (!budget.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
        
        budgetRepository.delete(budget);
    }

    private BudgetDto mapToDto(Budget budget) {
        BudgetDto dto = new BudgetDto();
        dto.setId(budget.getId());
        dto.setAmount(budget.getAmount());
        dto.setMonth(budget.getMonth());
        dto.setYear(budget.getYear());
        dto.setCategoryId(budget.getCategory().getId());
        dto.setCategoryName(budget.getCategory().getName());
        return dto;
    }
}
