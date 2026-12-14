package com.finance.controller;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final TransactionService service;

    public FinanceController(TransactionService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public FinancialSummary getSummary(
            @RequestParam String month,
            @RequestParam(required = false) BigDecimal budget) {

        if (budget != null && budget.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Budget must be positive"
            );
        }

        YearMonth period = YearMonth.parse(month);

        List<Transaction> transactions =
                service.getTransactionsByDate(
                        period.atDay(1),
                        period.atEndOfMonth()
                );

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expenses = BigDecimal.ZERO;

        Map<String, BigDecimal> categoryExpenses =
                new TreeMap<>();

        for (Transaction transaction : transactions) {

            if (transaction.getType() == Transaction.Type.INCOME) {
                income = income.add(transaction.getAmount());
            } else {
                expenses = expenses.add(transaction.getAmount());

                categoryExpenses.merge(
                        transaction.getCategory(),
                        transaction.getAmount(),
                        BigDecimal::add
                );
            }
        }

        BigDecimal balance = income.subtract(expenses);

        BigDecimal remainingBudget = budget == null
                ? null : budget.subtract(expenses);

        return new FinancialSummary(
                month,
                income,
                expenses,
                balance,
                budget,
                remainingBudget,
                categoryExpenses
        );
    }

    public record FinancialSummary(
            String month,
            BigDecimal totalIncome,
            BigDecimal totalExpenses,
            BigDecimal balance,
            BigDecimal budget,
            BigDecimal remainingBudget,
            Map<String, BigDecimal> categoryExpenses
    ) {}
}
