package com.wipro.bank.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
public class FraudAlertResponse {
    private Long id;
    private String riskLevel;
    private String alertReason;
    private Double riskScore;
    private boolean resolved;
    private LocalDateTime createdAt;
}
