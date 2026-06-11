package com.wipro.bank.dto;


import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanResponse {
    private Long id;
    private BigDecimal requestedAmount;
    private Integer tenureMonths;
    private String purpose;
    private String status;
    private Double eligibilityScore;
    private Double interestRate;
    private Double emiAmount;
    private String rejectionReason;
}