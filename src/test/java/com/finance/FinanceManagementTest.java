package com.finance;

import com.finance.model.Transaction;
import com.finance.repository.TransactionRepository;
import com.finance.service.TransactionService;
import com.finance.controller.FinanceController;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FinanceManagementTest {

    private TransactionRepository repository;
    private TransactionService service;

    @BeforeEach
    void setUp() {
        repository = mock(TransactionRepository.class);
        service = new TransactionService(repository);
    }

    private Transaction expense() {
        return new Transaction(
                "Supermarket",
                new BigDecimal("50.00"),
                LocalDate.of(2026, 12, 14),
                "Groceries",
                Transaction.Type.EXPENSE
        );
    }

    @Test
    void testCreateTransaction() {
        Transaction transaction = expense();

        when(repository.save(transaction))
                .thenReturn(transaction);

        assertEquals(transaction,
                service.createTransaction(transaction));

        verify(repository).save(transaction);
    }

    @Test
    void testGetTransaction() {
        Transaction transaction = expense();

        when(repository.findById(1L))
                .thenReturn(Optional.of(transaction));

        assertEquals(transaction,
                service.getTransactionById(1L));
    }

    @Test
    void testTransactionNotFound() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> service.getTransactionById(99L));
    }

    @Test
    void testDeleteTransaction() {
        Transaction transaction = expense();

        when(repository.findById(1L))
                .thenReturn(Optional.of(transaction));

        service.deleteTransaction(1L);

        verify(repository).delete(transaction);
    }

    @Test
    void testInvalidDateRange() {
        assertThrows(IllegalArgumentException.class,
                () -> service.getTransactionsByDate(
                        LocalDate.of(2026, 12, 31),
                        LocalDate.of(2026, 12, 1)
                ));
    }

    @Test
    void testFinancialSummary() {
        Transaction income = new Transaction(
                "Salary",
                new BigDecimal("2000.00"),
                LocalDate.of(2026, 12, 1),
                "Salary",
                Transaction.Type.INCOME
        );

        when(repository.findByDateBetween(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31)))
                .thenReturn(List.of(income, expense()));

        FinanceController controller =
                new FinanceController(service);

        var summary = controller.getSummary(
                "2026-12",
                new BigDecimal("500.00")
        );

        assertEquals(new BigDecimal("2000.00"),
                summary.totalIncome());

        assertEquals(new BigDecimal("50.00"),
                summary.totalExpenses());

        assertEquals(new BigDecimal("1950.00"),
                summary.balance());

        assertEquals(new BigDecimal("450.00"),
                summary.remainingBudget());
    }

    @Test
    void testInvalidBudget() {
        FinanceController controller =
                new FinanceController(service);

        assertThrows(IllegalArgumentException.class,
                () -> controller.getSummary(
                        "2026-12",
                        new BigDecimal("-100")
                ));
    }
}
