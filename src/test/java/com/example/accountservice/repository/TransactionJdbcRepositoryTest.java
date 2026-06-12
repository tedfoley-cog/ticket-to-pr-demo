package com.example.accountservice.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accountservice.domain.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TransactionJdbcRepositoryTest {

    @Autowired
    private TransactionJdbcRepository repository;

    @Test
    void searchByMerchantReturnsMatchesNewestFirst() {
        List<Transaction> results = repository.searchByMerchant("Home Depot");

        assertThat(results).hasSize(2);
        assertThat(results.get(0).getTxnDate()).isAfterOrEqualTo(results.get(1).getTxnDate());
        assertThat(results).allMatch(t -> t.getMerchantName().contains("Home Depot"));
    }

    @Test
    void findByAccountAndDateRangeReturnsWindowOldestFirst() {
        List<Transaction> results = repository.findByAccountAndDateRange(
                1L, LocalDate.parse("2026-01-01"), LocalDate.parse("2026-01-31"));

        assertThat(results).hasSize(3);
        // oldest first, and excludes the 2026-02-02 transaction
        assertThat(results.get(0).getTxnDate()).isEqualTo(LocalDate.parse("2026-01-05"));
        assertThat(results.get(2).getTxnDate()).isEqualTo(LocalDate.parse("2026-01-15"));
        assertThat(results).allMatch(t -> t.getAccountId().equals(1L));
    }

    @Test
    void sumForAccountAfterExcludesEarlierTransactions() {
        BigDecimal sum = repository.sumForAccountAfter(1L, LocalDate.parse("2026-01-31"));

        // only the 2026-02-02 Netflix charge of -15.99 is after 2026-01-31
        assertThat(sum).isEqualByComparingTo(new BigDecimal("-15.99"));
    }

    @Test
    void totalForAccountSumsAmounts() {
        BigDecimal total = repository.totalForAccount(2L);

        // -134.20 + 24.00 - 18.75
        assertThat(total).isEqualByComparingTo(new BigDecimal("-128.95"));
    }
}
