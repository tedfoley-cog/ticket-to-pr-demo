package com.example.accountservice.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.accountservice.domain.Transaction;
import java.math.BigDecimal;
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
    void totalForAccountSumsAmounts() {
        BigDecimal total = repository.totalForAccount(2L);

        // -134.20 + 24.00 - 18.75
        assertThat(total).isEqualByComparingTo(new BigDecimal("-128.95"));
    }
}
