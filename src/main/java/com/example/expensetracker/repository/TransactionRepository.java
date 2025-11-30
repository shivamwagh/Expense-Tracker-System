package com.example.expensetracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.expensetracker.entity.Transaction;
import com.example.expensetracker.entity.AppUser;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUser(AppUser user);
    List<Transaction> findByUserAndDateTimeBetween(AppUser user, LocalDateTime start, LocalDateTime end);
}
