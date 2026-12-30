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

    @Test
    void reportsAndDashboardAreReadableWithoutCaching() throws Exception {
        for (String route : new String[]{"/", "/reports", "/budgets", "/transactions"}) {
            mvc.perform(get(route))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"));
        }
    }

    @Test
    void headHealthAndOtherWriteMethodsRespectDemoContract() throws Exception {
        mvc.perform(head("/health")).andExpect(status().isOk())
            .andExpect(content().string(""));
        for (String method : new String[]{"PUT", "PATCH", "DELETE", "OPTIONS"}) {
            mvc.perform(request(org.springframework.http.HttpMethod.valueOf(method), "/transactions"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET, HEAD"));
        }
        mvc.perform(get("/unknown-demo-route")).andExpect(status().isForbidden());
    }

    @Test
    void rejectedRequestsRetainSecurityHeaders() throws Exception {
        mvc.perform(post("/transactions"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"));

        mvc.perform(get("/unknown-demo-route"))
            .andExpect(status().isForbidden())
            .andExpect(header().string("Cache-Control", "no-store"))
            .andExpect(header().string("X-Frame-Options", "DENY"))
            .andExpect(header().string("X-Content-Type-Options", "nosniff"))
            .andExpect(header().string("Referrer-Policy", "no-referrer"));
    }
}
