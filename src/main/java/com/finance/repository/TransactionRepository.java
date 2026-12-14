package com.finance.repository;

import com.finance.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByType(Transaction.Type type);

    List<Transaction> findByCategoryIgnoreCase(String category);

    List<Transaction> findByDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    List<Transaction> findAllByOrderByDateDesc();

    List<Transaction> findByTypeAndDateBetween(
            Transaction.Type type,
            LocalDate startDate,
            LocalDate endDate
    );
}
