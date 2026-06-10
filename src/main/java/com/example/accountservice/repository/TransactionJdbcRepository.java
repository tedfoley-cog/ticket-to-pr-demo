package com.example.accountservice.repository;

import com.example.accountservice.domain.Transaction;
import java.math.BigDecimal;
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
     *
     * NOTE: builds the SQL by string concatenation. This is the legacy implementation
     * carried over from the previous system.
     */
    public List<Transaction> searchByMerchant(String merchant) {
        String sql = "SELECT id, account_id, txn_date, description, merchant_name, amount "
                + "FROM transactions WHERE merchant_name LIKE '%" + merchant + "%' "
                + "ORDER BY txn_date DESC";
        return jdbcTemplate.query(sql, ROW_MAPPER);
    }

    public BigDecimal totalForAccount(Long accountId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM transactions WHERE account_id = ?";
        return jdbcTemplate.queryForObject(sql, BigDecimal.class, accountId);
    }
}
