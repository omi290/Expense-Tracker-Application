package com.spendwise.controller;

import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.service.BudgetService;
import com.spendwise.service.CategoryService;
import com.spendwise.service.TransactionService;
import com.spendwise.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class WebController {

    private final UserService userService;
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final BudgetService budgetService;

    @GetMapping("/")
    public String index() {
        if (userService.getCurrentUser() != null) {
            return "redirect:/dashboard";
        }
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        addUserToModel(model);
        return "dashboard";
    }

    @GetMapping("/transactions")
    public String transactions(Model model) {
        addUserToModel(model);
        model.addAttribute("transactions", transactionService.getAllTransactions());
        model.addAttribute("incomeCategories", categoryService.getCategoriesByType(TransactionType.INCOME));
        model.addAttribute("expenseCategories", categoryService.getCategoriesByType(TransactionType.EXPENSE));
        return "transactions";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        addUserToModel(model);
        model.addAttribute("categories", categoryService.getAllCategories());
        return "categories";
    }

    @GetMapping("/budgets")
    public String budgets(Model model) {
        addUserToModel(model);
        LocalDate now = LocalDate.now();
        model.addAttribute("budgets", budgetService.getBudgetsForMonthAndYear(now.getMonthValue(), now.getYear()));
        model.addAttribute("expenseCategories", categoryService.getCategoriesByType(TransactionType.EXPENSE));
        model.addAttribute("currentMonth", now.getMonth().toString());
        model.addAttribute("currentYear", now.getYear());
        return "budgets";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        addUserToModel(model);
        return "reports";
    }

    private void addUserToModel(Model model) {
        User user = userService.getCurrentUser();
        if (user != null) {
            model.addAttribute("username", user.getUsername());
        }
    }
}
