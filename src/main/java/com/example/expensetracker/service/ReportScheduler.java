package com.example.expensetracker.service;

import com.example.expensetracker.entity.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import com.example.expensetracker.repository.TransactionRepository;
import com.example.expensetracker.entity.AppUser;
import com.example.expensetracker.service.EmailService;
import com.example.expensetracker.service.CustomUserDetailsService;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

@Component
public class ReportScheduler {

    private static final Logger log = LoggerFactory.getLogger(ReportScheduler.class);

    private final TransactionRepository txRepo;
    private final CustomUserDetailsService userService;
    private final EmailService emailService;

    public ReportScheduler(TransactionRepository txRepo, CustomUserDetailsService userService, EmailService emailService) {
        this.txRepo = txRepo;
        this.userService = userService;
        this.emailService = emailService;
    }

    // First day of every month at 01:00
    @Scheduled(cron = "0 0 1 1 * ?")
    public void monthlySummary() {
        log.info("Starting monthly summary report generation");

        List<AppUser> users = userService.getAllUsers();
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        LocalDateTime start = lastMonth.atDay(1).atStartOfDay();
        LocalDateTime end = lastMonth.atEndOfMonth().atTime(23, 59, 59);

        for (AppUser user : users) {
            try {
                List<Transaction> transactions = txRepo.findByUserAndDateTimeBetween(user, start, end);
                double totalExpense = transactions.stream().mapToDouble(Transaction::getAmount).sum();

                log.info("Monthly summary for {}: transactions={}, total={}",
                        user.getUsername(), transactions.size(), String.format("%.2f", totalExpense));

                // Send email report
                emailService.sendMonthlyReport(user, transactions, lastMonth);

            } catch (Exception e) {
                log.error("Error processing monthly report for user {}: {}", user.getUsername(), e.getMessage());
            }
        }

        log.info("Monthly summary report generation completed");
    }

    // Optional: Manual trigger for testing (can be called via REST endpoint)
    public void generateManualReport(String username) {
        log.info("Generating manual report for user: {}", username);

        AppUser user = userService.findByUsername(username);
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime start = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime end = LocalDateTime.now();

        List<Transaction> transactions = txRepo.findByUserAndDateTimeBetween(user, start, end);
        emailService.sendMonthlyReport(user, transactions, currentMonth);

        log.info("Manual report sent for user: {}", username);
    }
}
