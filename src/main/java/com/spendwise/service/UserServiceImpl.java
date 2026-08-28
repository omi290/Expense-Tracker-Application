package com.spendwise.service;

import com.spendwise.dto.UserRegistrationDto;
import com.spendwise.entity.Category;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.repository.CategoryRepository;
import com.spendwise.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByUsername(registrationDto.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email is already in use");
        }

        User user = new User();
        user.setUsername(registrationDto.getUsername());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        
        User savedUser = userRepository.save(user);
        
        // Add default categories for the user
        createDefaultCategories(savedUser);
        
        return savedUser;
    }

    private void createDefaultCategories(User user) {
        String[] incomeCategories = {"Salary", "Freelance", "Investments", "Other Income"};
        String[] expenseCategories = {"Food", "Transportation", "Shopping", "Entertainment", "Bills", "Health", "Education", "Other Expense"};

        for (String name : incomeCategories) {
            Category category = new Category();
            category.setName(name);
            category.setType(TransactionType.INCOME);
            category.setDefault(false); // Make them specific to user so they can delete/edit them, OR we can set to true if global. Let's make them specific to user for better UX.
            category.setUser(user);
            categoryRepository.save(category);
        }

        for (String name : expenseCategories) {
            Category category = new Category();
            category.setName(name);
            category.setType(TransactionType.EXPENSE);
            category.setDefault(false);
            category.setUser(user);
            categoryRepository.save(category);
        }
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        String username = authentication.getName();
        return findByUsername(username);
    }
}
