package com.example.accountservice.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Account statement for a date window: holder, opening/closing balance, and the
 * transactions in the window (newest first) with a running balance per line.
 */
public record StatementResponse(
        Long accountId,
        String accountNumber,
        String holderName,
        LocalDate from,
        LocalDate to,
        BigDecimal openingBalance,
        BigDecimal closingBalance,
        List<Line> lines) {

    public record Line(LocalDate txnDate, String description, String merchantName,
                       BigDecimal amount, BigDecimal runningBalance) {
    }
}
