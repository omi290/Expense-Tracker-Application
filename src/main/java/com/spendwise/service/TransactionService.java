package com.spendwise.service;

import com.spendwise.dto.TransactionDto;
import com.spendwise.entity.Category;
import com.spendwise.entity.Transaction;
import com.spendwise.entity.TransactionType;
import com.spendwise.entity.User;
import com.spendwise.exception.ResourceNotFoundException;
import com.spendwise.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final UserService userService;

    public List<TransactionDto> getAllTransactions() {
        User user = userService.getCurrentUser();
        return transactionRepository.findByUserIdOrderByTransactionDateDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public TransactionDto getTransactionById(Long id) {
        Transaction transaction = getTransactionEntity(id);
        return mapToDto(transaction);
    }

    public TransactionDto createTransaction(TransactionDto transactionDto) {
        User user = userService.getCurrentUser();
        Category category = categoryService.getCategoryEntity(transactionDto.getCategoryId());

        Transaction transaction = new Transaction();
        transaction.setAmount(transactionDto.getAmount());
        transaction.setType(transactionDto.getType());
        transaction.setDescription(transactionDto.getDescription());
        transaction.setTransactionDate(transactionDto.getTransactionDate());
        transaction.setCategory(category);
        transaction.setUser(user);

        return mapToDto(transactionRepository.save(transaction));
    }

    public TransactionDto updateTransaction(Long id, TransactionDto transactionDto) {
        Transaction transaction = getTransactionEntity(id);
        Category category = categoryService.getCategoryEntity(transactionDto.getCategoryId());

        transaction.setAmount(transactionDto.getAmount());
        transaction.setType(transactionDto.getType());
        transaction.setDescription(transactionDto.getDescription());
        transaction.setTransactionDate(transactionDto.getTransactionDate());
        transaction.setCategory(category);

        return mapToDto(transactionRepository.save(transaction));
    }

    public void deleteTransaction(Long id) {
        Transaction transaction = getTransactionEntity(id);
        transactionRepository.delete(transaction);
    }
    
    private Transaction getTransactionEntity(Long id) {
        User user = userService.getCurrentUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
                
        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied to this transaction");
        }
        return transaction;
    }

    private TransactionDto mapToDto(Transaction transaction) {
        TransactionDto dto = new TransactionDto();
        dto.setId(transaction.getId());
        dto.setAmount(transaction.getAmount());
        dto.setType(transaction.getType());
        dto.setDescription(transaction.getDescription());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setCategoryId(transaction.getCategory().getId());
        dto.setCategoryName(transaction.getCategory().getName());
        return dto;
    }
}
