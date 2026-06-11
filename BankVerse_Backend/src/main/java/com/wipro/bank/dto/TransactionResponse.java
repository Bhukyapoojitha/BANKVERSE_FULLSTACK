package com.wipro.bank.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {
    private Long id;
    private String transactionId;
    private BigDecimal amount;
    private String type;
    private String status;
    private String description;
    private String category;
    private Double riskScore;
    private LocalDateTime createdAt;
}