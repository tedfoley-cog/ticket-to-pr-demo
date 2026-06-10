package com.example.accountservice.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    private Long id;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "txn_date", nullable = false)
    private LocalDate txnDate;

    @Column(nullable = false)
    private String description;

    @Column(name = "merchant_name", nullable = false)
    private String merchantName;

    @Column(nullable = false)
    private BigDecimal amount;

    protected Transaction() {
    }

    public Transaction(Long id, Long accountId, LocalDate txnDate, String description,
                       String merchantName, BigDecimal amount) {
        this.id = id;
        this.accountId = accountId;
        this.txnDate = txnDate;
        this.description = description;
        this.merchantName = merchantName;
        this.amount = amount;
    }

    public Long getId() {
        return id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public LocalDate getTxnDate() {
        return txnDate;
    }

    public String getDescription() {
        return description;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
