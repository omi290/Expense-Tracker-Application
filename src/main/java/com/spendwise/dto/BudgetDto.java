package com.spendwise.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetDto {
    private Long id;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    private BigDecimal amount;

    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private int month;

    @Min(value = 2000, message = "Invalid year")
    private int year;

    @NotNull(message = "Category is required")
    private Long categoryId;

    private String categoryName;
    
    // For display/reporting purposes
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private double percentageSpent;
}
