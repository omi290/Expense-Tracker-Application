package com.spendwise.repository;

import com.spendwise.entity.Category;
import com.spendwise.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByUserIdOrIsDefaultTrue(Long userId);
    List<Category> findByUserIdAndTypeOrIsDefaultTrueAndType(Long userId, TransactionType type1, TransactionType type2);
    
    // We can just query by userId or default and then filter by type in code if JPQL gets messy, 
    // but here's a clean custom query:
    @org.springframework.data.jpa.repository.Query("SELECT c FROM Category c WHERE (c.user.id = :userId OR c.isDefault = true) AND c.type = :type")
    List<Category> findAvailableCategoriesByUserAndType(Long userId, TransactionType type);
}
