package com.example.accountservice.repository;

import com.example.accountservice.domain.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Legacy data-access layer for transaction search. Predates the move to Spring Data JPA
 * and is still wired into the public search endpoint.
 */
@Repository
public class TransactionJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    public TransactionJdbcRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Transaction> ROW_MAPPER = (rs, rowNum) -> new Transaction(
            rs.getLong("id"),
            rs.getLong("account_id"),
            rs.getObject("txn_date", java.time.LocalDate.class),
            rs.getString("description"),
            rs.getString("merchant_name"),
            rs.getBigDecimal("amount"));

    /**
     * Find transactions whose merchant name matches the supplied term.
     */
    public List<Transaction> searchByMerchant(String merchant) {
        String sql = "SELECT id, account_id, txn_date, description, merchant_name, amount "
                + "FROM transactions WHERE merchant_name LIKE ? "
                + "ORDER BY txn_date DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER, "%" + merchant + "%");
    }

    /**
     * Transactions for an account within the inclusive date window, oldest first.
     */
    public List<Transaction> findByAccountAndDateRange(Long accountId, LocalDate from, LocalDate to) {
        String sql = "SELECT id, account_id, txn_date, description, merchant_name, amount "
                + "FROM transactions WHERE account_id = ? AND txn_date BETWEEN ? AND ? "
                + "ORDER BY txn_date ASC, id ASC";
        return jdbcTemplate.query(sql, ROW_MAPPER, accountId, from, to);
    }

    /**
     * Sum of transaction amounts for an account strictly after the given date.
     */
    public BigDecimal sumForAccountAfter(Long accountId, LocalDate date) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions "
                + "WHERE account_id = ? AND txn_date > ?";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, accountId, date);
    }

    public BigDecimal totalForAccount(Long accountId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE account_id = ?";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, accountId);
    }
}
