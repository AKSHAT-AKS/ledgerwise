package com.akshat.ledgerwise.controller;

import com.akshat.ledgerwise.model.Category;
import com.akshat.ledgerwise.model.FinancialTransaction;
import com.akshat.ledgerwise.model.TransactionType;
import com.akshat.ledgerwise.service.FinanceService;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TransactionControllerCsvTest {

    @Test
    void exportEscapesCsvSyntaxAndNeutralizesFormulaCells() {
        FinanceService finance = mock(FinanceService.class);
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setTransactionDate(LocalDate.of(2026, 12, 30));
        transaction.setType(TransactionType.EXPENSE);
        transaction.setCategory(Category.FOOD);
        transaction.setDescription("=HYPERLINK(\"https://example.invalid\",\"open\")");
        transaction.setAmount(new BigDecimal("12.50"));
        transaction.setNotes("  +SUM(1,2)");
        when(finance.allTransactions()).thenReturn(List.of(transaction));

        ResponseEntity<byte[]> response = new TransactionController(finance).export(
                null, null, null, null, null);
        String csv = new String(response.getBody(), StandardCharsets.UTF_8);

        assertThat(response.getHeaders().getContentType().toString())
                .isEqualTo("text/csv;charset=UTF-8");
        String expected = """
                Date,Type,Category,Description,Amount,Notes
                "2026-12-30","EXPENSE","Food & Dining","'=HYPERLINK(""https://example.invalid"",""open"")","12.50","'  +SUM(1,2)"
                """.replace("\n", "\r\n");
        assertThat(csv).isEqualTo(expected);
    }

    @Test
    void exportNeutralizesFormulaAfterUnicodeWhitespace() {
        FinanceService finance = mock(FinanceService.class);
        FinancialTransaction transaction = new FinancialTransaction();
        transaction.setTransactionDate(LocalDate.of(2026, 12, 30));
        transaction.setType(TransactionType.EXPENSE);
        transaction.setCategory(Category.FOOD);
        transaction.setDescription("\u2003@SUM(1,2)");
        transaction.setAmount(new BigDecimal("1.00"));
        transaction.setNotes("");
        when(finance.allTransactions()).thenReturn(List.of(transaction));

        ResponseEntity<byte[]> response = new TransactionController(finance).export(
                null, null, null, null, null);
        String csv = new String(response.getBody(), StandardCharsets.UTF_8);

        assertThat(csv).isEqualTo(
                "Date,Type,Category,Description,Amount,Notes\r\n"
                + "\"2026-12-30\",\"EXPENSE\",\"Food & Dining\","
                + "\"'\u2003@SUM(1,2)\",\"1.00\",\"\"\r\n");
    }
}
