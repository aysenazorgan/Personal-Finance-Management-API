package com.finance.controller;

import com.finance.model.Transaction;
import com.finance.service.TransactionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction create(
            @Valid @RequestBody Transaction transaction) {

        return service.createTransaction(transaction);
    }

    @GetMapping
    public List<Transaction> getAll() {
        return service.getAllTransactions();
    }

    @GetMapping("/{id}")
    public Transaction getById(@PathVariable Long id) {
        return service.getTransactionById(id);
    }

    @PutMapping("/{id}")
    public Transaction update(
            @PathVariable Long id,
            @Valid @RequestBody Transaction transaction) {

        return service.updateTransaction(id, transaction);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.deleteTransaction(id);
    }

    @GetMapping("/type/{type}")
    public List<Transaction> getByType(
            @PathVariable Transaction.Type type) {

        return service.getTransactionsByType(type);
    }

    @GetMapping("/category/{category}")
    public List<Transaction> getByCategory(
            @PathVariable String category) {

        return service.getTransactionsByCategory(category);
    }

    @GetMapping("/date-range")
    public List<Transaction> getByDate(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return service.getTransactionsByDate(
                startDate, endDate
        );
    }
}
