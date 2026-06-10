package com.example.accountservice.service;

import com.example.accountservice.domain.Transaction;
import com.example.accountservice.repository.TransactionJdbcRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final TransactionJdbcRepository transactionRepository;

    public TransactionService(TransactionJdbcRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> searchByMerchant(String merchant) {
        if (merchant == null || merchant.isBlank()) {
            throw new IllegalArgumentException("merchant query parameter is required");
        }
        return transactionRepository.searchByMerchant(merchant);
    }
}
