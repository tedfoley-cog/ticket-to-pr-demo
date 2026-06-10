package com.example.accountservice.web.dto;

import com.example.accountservice.domain.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(Long id, Long accountId, LocalDate txnDate,
                                  String description, String merchantName, BigDecimal amount) {

    public static TransactionResponse from(Transaction txn) {
        return new TransactionResponse(
                txn.getId(),
                txn.getAccountId(),
                txn.getTxnDate(),
                txn.getDescription(),
                txn.getMerchantName(),
                txn.getAmount());
    }
}
