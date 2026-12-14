package com.akshat.ledgerwise;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DemoReportArithmeticTest {
    @Autowired MockMvc mvc;

    @Test
    void reportReconcilesSyntheticIncomeExpensesAndBalance() throws Exception {
        YearMonth month = YearMonth.now().minusMonths(1);
        Map<String, Object> model = mvc.perform(get("/reports").param("month", month.toString()))
            .andExpect(status().isOk())
            .andExpect(view().name("reports"))
            .andReturn().getModelAndView().getModel();
        assertThat((BigDecimal) model.get("income")).isEqualByComparingTo("25000");
        assertThat((BigDecimal) model.get("expense")).isEqualByComparingTo("4874");
        assertThat((BigDecimal) model.get("balance")).isEqualByComparingTo("20126");
        List<?> trend = (List<?>) model.get("cashFlow");
        assertThat(trend).hasSize(6);
        Map<?, ?> last = (Map<?, ?>) trend.get(5);
        assertThat(last.get("month")).isEqualTo(month.toString());
        assertThat((BigDecimal) last.get("expense")).isEqualByComparingTo("4874");
        assertThat(last.get("incomePercent")).isEqualTo(100);
    }

    @Test
    void historicalEmptyReportHasZeroTotalsAndNoDivisionByZero() throws Exception {
        String month = YearMonth.now().minusMonths(12).toString();
        Map<String, Object> model = mvc.perform(get("/reports").param("month", month))
            .andExpect(status().isOk())
            .andReturn().getModelAndView().getModel();
        for (String key : List.of("income", "expense", "balance")) {
            assertThat((BigDecimal) model.get(key)).isEqualByComparingTo("0");
        }
        assertThat((Map<?, ?>) model.get("categoryTotals")).isEmpty();
        List<?> trend = (List<?>) model.get("cashFlow");
        assertThat(trend).hasSize(6);
        for (Object item : trend) {
            Map<?, ?> row = (Map<?, ?>) item;
            assertThat(row.get("incomePercent")).isEqualTo(0);
            assertThat(row.get("expensePercent")).isEqualTo(0);
        }
    }
}
