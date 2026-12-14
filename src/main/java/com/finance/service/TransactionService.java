package com.finance.service;

import com.finance.model.Transaction;
import com.finance.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction createTransaction(Transaction transaction) {
        return repository.save(transaction);
    }

    public List<Transaction> getAllTransactions() {
        return repository.findAllByOrderByDateDesc();
    }

    public Transaction getTransactionById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Transaction not found: " + id
                ));
    }

    public Transaction updateTransaction(
            Long id, Transaction updated) {

        Transaction existing = getTransactionById(id);

        existing.setDescription(updated.getDescription());
        existing.setAmount(updated.getAmount());
        existing.setDate(updated.getDate());
        existing.setCategory(updated.getCategory());
        existing.setType(updated.getType());

        return repository.save(existing);
    }

    public void deleteTransaction(Long id) {
        Transaction transaction = getTransactionById(id);
        repository.delete(transaction);
    }

    public List<Transaction> getTransactionsByType(
            Transaction.Type type) {

        return repository.findByType(type);
    }

    public List<Transaction> getTransactionsByCategory(
            String category) {

        return repository.findByCategoryIgnoreCase(category);
    }

    public List<Transaction> getTransactionsByDate(
            LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date must not be after end date"
            );
        }

        return repository.findByDateBetween(
                startDate, endDate
        );
    }
}
