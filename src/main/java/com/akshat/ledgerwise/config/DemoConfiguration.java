package com.akshat.ledgerwise.config;

import com.akshat.ledgerwise.model.*;
import com.akshat.ledgerwise.service.FinanceService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Set;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@Profile("demo")
public class DemoConfiguration {
    private static final Set<String> READ_ROUTES = Set.of(
        "/", "/transactions", "/transactions/export", "/budgets", "/reports", "/css/app.css", "/favicon.ico"
    );

    @Bean
    ApplicationRunner seedDemoData(FinanceService finance) {
        return args -> {
            if (!finance.allTransactions().isEmpty()) return;
            YearMonth current = YearMonth.now();
            for (int offset = 5; offset >= 0; offset--) {
                YearMonth month = current.minusMonths(offset);
                seed(finance, month, 1, TransactionType.INCOME, Category.SALARY,
                    "Fictional monthly allowance", "25000.00");
                seed(finance, month, 2, TransactionType.EXPENSE, Category.FOOD,
                    "Sample groceries", String.valueOf(1800 + offset * 85));
                seed(finance, month, 3, TransactionType.EXPENSE, Category.TRANSPORT,
                    "Sample transport pass", "950.00");
                seed(finance, month, 4, TransactionType.EXPENSE, Category.EDUCATION,
                    "Sample course material", String.valueOf(1200 + offset * 40));
                seed(finance, month, 5, TransactionType.EXPENSE, Category.BILLS,
                    "Sample internet bill", "799.00");
            }
            budget(finance, current, Category.FOOD, "3000.00");
            budget(finance, current, Category.TRANSPORT, "1500.00");
            budget(finance, current, Category.EDUCATION, "2500.00");
        };
    }

    private void seed(FinanceService finance, YearMonth month, int day, TransactionType type,
                      Category category, String label, String amount) {
        FinancialTransaction t = new FinancialTransaction();
        t.setTransactionDate(month.atDay(day));
        t.setType(type);
        t.setCategory(category);
        t.setDescription(label);
        t.setAmount(new BigDecimal(amount));
        t.setNotes("Synthetic demonstration record");
        finance.saveTransaction(t);
    }

    private void budget(FinanceService finance, YearMonth month, Category category, String limit) {
        MonthlyBudget b = new MonthlyBudget();
        b.setMonthKey(month.toString());
        b.setCategory(category);
        b.setLimitAmount(new BigDecimal(limit));
        finance.saveBudget(b);
    }

    @Bean
    OncePerRequestFilter demoReadOnlyFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                    FilterChain chain) throws ServletException, IOException {
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.setHeader("X-Frame-Options", "DENY");
                response.setHeader("Cache-Control", "no-store");
                response.setHeader("Referrer-Policy", "no-referrer");
                response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=()");
                String method = request.getMethod();
                String path = request.getServletPath();
                if (path == null || path.isEmpty()) path = request.getRequestURI();
                if (!"GET".equals(method) && !"HEAD".equals(method)) {
                    response.setStatus(405);
                    response.setHeader("Allow", "GET, HEAD");
                    response.setContentType("text/plain;charset=UTF-8");
                    response.getWriter().write("Read-only demo. Use the separate browser sandbox to edit sample records.");
                    return;
                }
                if ("/health".equals(path)) {
                    response.setContentType("application/json");
                    if ("GET".equals(method))
                        response.getWriter().write("{\"status\":\"ok\",\"mode\":\"read-only-synthetic\"}");
                    return;
                }
                if (!READ_ROUTES.contains(path)) {
                    response.setStatus(403);
                    response.setContentType("text/plain;charset=UTF-8");
                    if ("GET".equals(method))
                        response.getWriter().write("This route is disabled in the read-only public demo.");
                    return;
                }
                chain.doFilter(request, response);
            }
        };
    }
}
