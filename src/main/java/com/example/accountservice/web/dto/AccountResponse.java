package com.example.accountservice.web.dto;

import com.example.accountservice.domain.Account;
import java.math.BigDecimal;

public record AccountResponse(Long id, String accountNumber, String holderName, BigDecimal balance) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getHolderName(),
                account.getBalance());
    }
}
