package com.spendwise.service;

import com.spendwise.dto.CategoryDto;
import com.spendwise.entity.Category;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public List<CategoryDto> getAllCategories() {
        User user = userService.getCurrentUser();
        return categoryRepository.findByUserIdOrIsDefaultTrue(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<CategoryDto> getCategoriesByType(TransactionType type) {
        User user = userService.getCurrentUser();
        return categoryRepository.findAvailableCategoriesByUserAndType(user.getId(), type)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public CategoryDto createCategory(CategoryDto categoryDto) {
        User user = userService.getCurrentUser();
        
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setType(categoryDto.getType());
        category.setUser(user);
        category.setDefault(false);
        
        return mapToDto(categoryRepository.save(category));
    }

    public CategoryDto updateCategory(Long id, CategoryDto categoryDto) {
        User user = userService.getCurrentUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
                
        if (category.isDefault() || !category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Cannot edit this category");
        }
        
        category.setName(categoryDto.getName());
        category.setType(categoryDto.getType());
        
        return mapToDto(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {
        User user = userService.getCurrentUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
                
        if (category.isDefault() || !category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Cannot delete this category");
        }
        
        categoryRepository.delete(category);
    }
    
    public Category getCategoryEntity(Long id) {
        User user = userService.getCurrentUser();
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
                
        if (!category.isDefault() && !category.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to this category");
        }
        return category;
    }

    private CategoryDto mapToDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setType(category.getType());
        dto.setDefault(category.isDefault());
        return dto;
    }
}
