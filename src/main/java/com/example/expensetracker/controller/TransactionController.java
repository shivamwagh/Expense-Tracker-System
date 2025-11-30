package com.example.expensetracker.controller;

import com.example.expensetracker.dto.TransactionDto;
import com.example.expensetracker.entity.Transaction;
import com.example.expensetracker.service.TransactionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService txService;

    public TransactionController(TransactionService txService) {
        this.txService = txService;
    }

    @PostMapping
    public Transaction create(@AuthenticationPrincipal UserDetails ud, @Valid @RequestBody TransactionDto dto) {
        Transaction t = Transaction.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .dateTime(dto.getDateTime())
                .build();
        return txService.createTransaction(ud.getUsername(), t);
    }

    @GetMapping
    public List<Transaction> getAll(@AuthenticationPrincipal UserDetails ud) {
        return txService.getUserTransactions(ud.getUsername());
    }

    @PutMapping("/{id}")
    public Transaction update(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id, @Valid @RequestBody TransactionDto dto) {
        Transaction t = Transaction.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .amount(dto.getAmount())
                .category(dto.getCategory())
                .dateTime(dto.getDateTime())
                .build();
        return txService.updateTransaction(id, t, ud.getUsername());
    }

    @DeleteMapping("/{id}")
    public String delete(@AuthenticationPrincipal UserDetails ud, @PathVariable Long id) {
        txService.deleteTransaction(id, ud.getUsername());
        return "Deleted";
    }
}
