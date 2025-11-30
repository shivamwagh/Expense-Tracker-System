package com.example.expensetracker.service;

import com.example.expensetracker.entity.*;
import com.example.expensetracker.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository txRepo;
    private final CustomUserDetailsService userService;

    public TransactionService(TransactionRepository txRepo, CustomUserDetailsService userService) {
        this.txRepo = txRepo;
        this.userService = userService;
    }

    public Transaction createTransaction(String username, Transaction t) {
        AppUser user = userService.findByUsername(username);
        t.setUser(user);
        if (t.getDateTime() == null) t.setDateTime(LocalDateTime.now());
        return txRepo.save(t);
    }

    public List<Transaction> getUserTransactions(String username) {
        AppUser user = userService.findByUsername(username);
        return txRepo.findByUser(user);
    }

    public Transaction updateTransaction(Long id, Transaction updated, String username) {
        Transaction tx = txRepo.findById(id).orElseThrow();
        if (!tx.getUser().getUsername().equals(username)) throw new RuntimeException("Forbidden");
        tx.setTitle(updated.getTitle());
        tx.setDescription(updated.getDescription());
        tx.setAmount(updated.getAmount());
        tx.setCategory(updated.getCategory());
        tx.setDateTime(updated.getDateTime());
        return txRepo.save(tx);
    }

    public void deleteTransaction(Long id, String username) {
        Transaction tx = txRepo.findById(id).orElseThrow();
        if (!tx.getUser().getUsername().equals(username)) throw new RuntimeException("Forbidden");
        txRepo.delete(tx);
    }
}
