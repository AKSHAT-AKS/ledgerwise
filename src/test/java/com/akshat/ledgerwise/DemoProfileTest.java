package com.akshat.ledgerwise;

import com.akshat.ledgerwise.model.TransactionType;
import com.akshat.ledgerwise.service.FinanceService;
import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DemoProfileTest {
    @Autowired MockMvc mvc;
    @Autowired FinanceService finance;

    @Test
    void syntheticRecordsAreSeeded() {
        YearMonth now = YearMonth.now();
        assertThat(finance.allTransactions()).hasSize(30);
        assertThat(finance.total(TransactionType.INCOME, now.atDay(1), now.atEndOfMonth()))
            .isEqualByComparingTo(new BigDecimal("25000"));
        assertThat(finance.budgetsFor(now.toString())).hasSize(3);
    }

    @Test
    void writesAndConsoleAreBlocked() throws Exception {
        int before = finance.allTransactions().size();
        mvc.perform(post("/transactions")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/transactions/1/delete")).andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/budgets")).andExpect(status().isMethodNotAllowed());
        mvc.perform(get("/transactions/new")).andExpect(status().isForbidden());
        mvc.perform(get("/h2-console")).andExpect(status().isForbidden());
        assertThat(finance.allTransactions()).hasSize(before);
    }

    @Test
    void healthAndCsvAreAccessible() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("read-only-synthetic")));
        mvc.perform(get("/transactions/export").param("q", "groceries"))
            .andExpect(status().isOk())
            .andExpect(content().string(org.hamcrest.Matchers.containsString("Sample groceries")));
    }
}
