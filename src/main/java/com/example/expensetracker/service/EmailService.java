package com.example.expensetracker.service;

import com.example.expensetracker.entity.AppUser;
import com.example.expensetracker.entity.Category;
import com.example.expensetracker.entity.Transaction;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final boolean emailEnabled;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.from}") String fromEmail,
                        @Value("${app.mail.enabled}") boolean emailEnabled) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.emailEnabled = emailEnabled;
    }

    public void sendMonthlyReport(AppUser user, List<Transaction> transactions, YearMonth reportMonth) {
        if (!emailEnabled) {
            log.info("Email is disabled. Skipping email for user: {}", user.getUsername());
            return;
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            log.warn("User {} has no email address. Skipping email.", user.getUsername());
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Monthly Expense Report - " + reportMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")));

            String emailContent = generateEmailContent(user, transactions, reportMonth);
            helper.setText(emailContent, true);

            mailSender.send(message);
            log.info("Monthly report sent successfully to: {}", user.getEmail());

        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", user.getEmail(), e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error sending email to {}: {}", user.getEmail(), e.getMessage());
        }
    }

    private String generateEmailContent(AppUser user, List<Transaction> transactions, YearMonth reportMonth) {
        double totalAmount = transactions.stream().mapToDouble(Transaction::getAmount).sum();

        // Group transactions by category
        Map<Category, List<Transaction>> transactionsByCategory = transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategory));

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html>");
        html.append("<html><head><meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; color: #333; }");
        html.append("h1 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 10px; }");
        html.append("h2 { color: #34495e; margin-top: 30px; }");
        html.append(".summary { background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0; }");
        html.append(".category { margin: 15px 0; }");
        html.append(".category h3 { color: #27ae60; margin-bottom: 10px; }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 10px 0; }");
        html.append("th, td { padding: 8px; text-align: left; border-bottom: 1px solid #ddd; }");
        html.append("th { background-color: #3498db; color: white; }");
        html.append(".amount { text-align: right; font-weight: bold; }");
        html.append(".total { font-size: 18px; font-weight: bold; color: #e74c3c; }");
        html.append("</style></head><body>");

        html.append("<h1>Monthly Expense Report</h1>");
        html.append("<p>Hello ").append(user.getUsername()).append(",</p>");
        html.append("<p>Here's your expense summary for <strong>")
                .append(reportMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
                .append("</strong>:</p>");

        // Summary section
        html.append("<div class='summary'>");
        html.append("<h2>Summary</h2>");
        html.append("<p><strong>Total Transactions:</strong> ").append(transactions.size()).append("</p>");
        html.append("<p class='total'><strong>Total Amount:</strong> $").append(String.format("%.2f", totalAmount)).append("</p>");
        html.append("</div>");

        // Category breakdown
        if (!transactionsByCategory.isEmpty()) {
            html.append("<h2>Breakdown by Category</h2>");

            for (Map.Entry<Category, List<Transaction>> entry : transactionsByCategory.entrySet()) {
                Category category = entry.getKey();
                List<Transaction> categoryTransactions = entry.getValue();
                double categoryTotal = categoryTransactions.stream().mapToDouble(Transaction::getAmount).sum();

                html.append("<div class='category'>");
                html.append("<h3>").append(category.name()).append(" - $").append(String.format("%.2f", categoryTotal)).append("</h3>");

                if (categoryTransactions.size() <= 10) {
                    // Show all transactions if 10 or fewer
                    html.append("<table>");
                    html.append("<tr><th>Date</th><th>Title</th><th>Description</th><th>Amount</th></tr>");

                    for (Transaction tx : categoryTransactions) {
                        html.append("<tr>");
                        html.append("<td>").append(tx.getDateTime().format(DateTimeFormatter.ofPattern("MMM dd"))).append("</td>");
                        html.append("<td>").append(tx.getTitle()).append("</td>");
                        html.append("<td>").append(tx.getDescription() != null ? tx.getDescription() : "").append("</td>");
                        html.append("<td class='amount'>$").append(String.format("%.2f", tx.getAmount())).append("</td>");
                        html.append("</tr>");
                    }
                    html.append("</table>");
                } else {
                    // Show summary for categories with many transactions
                    html.append("<p>").append(categoryTransactions.size()).append(" transactions totaling $")
                            .append(String.format("%.2f", categoryTotal)).append("</p>");
                }
                html.append("</div>");
            }
        }

        html.append("<hr style='margin: 30px 0;'>");
        html.append("<p style='color: #7f8c8d; font-size: 12px;'>");
        html.append("This is an automated report from your Expense Tracker System. ");
        html.append("Generated on ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' HH:mm")));
        html.append("</p>");
        html.append("</body></html>");

        return html.toString();
    }
}