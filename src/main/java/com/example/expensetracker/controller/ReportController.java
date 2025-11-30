package com.example.expensetracker.controller;

import com.example.expensetracker.service.ReportScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final ReportScheduler reportScheduler;

    public ReportController(ReportScheduler reportScheduler) {
        this.reportScheduler = reportScheduler;
    }

    @PostMapping("/send-manual")
    public ResponseEntity<String> sendManualReport(@AuthenticationPrincipal UserDetails userDetails) {
        try {
            log.info("Manual report request received for user: {}", userDetails.getUsername());
            reportScheduler.generateManualReport(userDetails.getUsername());
            log.info("Manual report processing completed for user: {}", userDetails.getUsername());
            return ResponseEntity.ok("Report sent successfully to your email");
        } catch (Exception e) {
            log.error("Error sending manual report for user {}: {}", userDetails.getUsername(), e.getMessage());
            return ResponseEntity.badRequest().body("Error sending report: " + e.getMessage());
        }
    }

    @PostMapping("/send-to-user/{username}")
    public ResponseEntity<String> sendReportToUser(@PathVariable String username) {
        try {
            log.info("Admin report request received for user: {}", username);
            reportScheduler.generateManualReport(username);
            log.info("Admin report processing completed for user: {}", username);
            return ResponseEntity.ok("Report sent successfully to " + username);
        } catch (Exception e) {
            log.error("Error sending admin report for user {}: {}", username, e.getMessage());
            return ResponseEntity.badRequest().body("Error sending report: " + e.getMessage());
        }
    }
}