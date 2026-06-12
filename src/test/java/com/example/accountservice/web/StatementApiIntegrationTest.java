package com.example.accountservice.web;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StatementApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Account 1 (Ada Lovelace), Jan 2026 window. Current balance 1875.40; the only
    // transaction after 2026-01-31 is -15.99, so closing = 1875.40 - (-15.99) = 1891.39.
    // Window txns: -82.15, -6.50, +2400.00 (sum 2311.35) => opening = 1891.39 - 2311.35 = -419.96.
    @Test
    void returnsStatementWithRunningBalancesNewestFirst() throws Exception {
        mockMvc.perform(get("/api/accounts/1/statement")
                        .param("from", "2026-01-01").param("to", "2026-01-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.holderName", is("Ada Lovelace")))
                .andExpect(jsonPath("$.accountNumber", is("ACCT-1001")))
                .andExpect(jsonPath("$.openingBalance", is(-419.96)))
                .andExpect(jsonPath("$.closingBalance", is(1891.39)))
                .andExpect(jsonPath("$.lines", hasSize(3)))
                // newest first
                .andExpect(jsonPath("$.lines[0].txnDate", is("2026-01-15")))
                .andExpect(jsonPath("$.lines[0].amount", is(2400.00)))
                .andExpect(jsonPath("$.lines[0].runningBalance", is(1891.39)))
                .andExpect(jsonPath("$.lines[1].txnDate", is("2026-01-09")))
                .andExpect(jsonPath("$.lines[1].runningBalance", is(-508.61)))
                .andExpect(jsonPath("$.lines[2].txnDate", is("2026-01-05")))
                .andExpect(jsonPath("$.lines[2].runningBalance", is(-502.11)));
    }

    @Test
    void rejectsFromAfterToWith400() throws Exception {
        mockMvc.perform(get("/api/accounts/1/statement")
                        .param("from", "2026-02-01").param("to", "2026-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.message", is("from must be on or before to")));
    }

    @Test
    void returns404ForUnknownAccount() throws Exception {
        mockMvc.perform(get("/api/accounts/999/statement")
                        .param("from", "2026-01-01").param("to", "2026-01-31"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
