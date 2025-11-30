package com.example.expensetracker.dto;

import com.example.expensetracker.entity.Category;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class TransactionDto {
    @NotBlank
    private String title;
    private String description;
    @NotNull
    private Double amount;
    @NotNull
    private Category category;
    private LocalDateTime dateTime;
}
