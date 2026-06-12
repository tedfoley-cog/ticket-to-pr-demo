package com.example.accountservice.service;

import com.example.accountservice.domain.Account;
import com.example.accountservice.domain.Transaction;
import com.example.accountservice.repository.AccountRepository;
import com.example.accountservice.repository.TransactionJdbcRepository;
import com.example.accountservice.web.dto.StatementResponse;
import com.example.accountservice.web.error.NotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Builds an account statement for a date window. Balances are reconciled against the
 * account's current balance: closing = current - (transactions after {@code to}), and
 * each line's running balance is rebuilt forward from the opening balance.
 */
@Service
public class StatementService {

    private final AccountRepository accountRepository;
    private final TransactionJdbcRepository transactionRepository;

    public StatementService(AccountRepository accountRepository,
                            TransactionJdbcRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public StatementResponse buildStatement(Long accountId, LocalDate from, LocalDate to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("from and to are required (YYYY-MM-DD)");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("from must be on or before to");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new NotFoundException("Account not found: " + accountId));

        List<Transaction> window = transactionRepository.findByAccountAndDateRange(accountId, from, to);
        BigDecimal sumAfterTo = transactionRepository.sumForAccountAfter(accountId, to);

        BigDecimal closing = money(account.getBalance().subtract(sumAfterTo));
        BigDecimal windowTotal = window.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal opening = money(closing.subtract(windowTotal));

        List<StatementResponse.Line> lines = new ArrayList<>();
        BigDecimal running = opening;
        for (Transaction txn : window) {
            running = money(running.add(txn.getAmount()));
            lines.add(new StatementResponse.Line(
                    txn.getTxnDate(), txn.getDescription(), txn.getMerchantName(),
                    money(txn.getAmount()), running));
        }
        Collections.reverse(lines); // newest first

        return new StatementResponse(
                account.getId(), account.getAccountNumber(), account.getHolderName(),
                from, to, opening, closing, lines);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
