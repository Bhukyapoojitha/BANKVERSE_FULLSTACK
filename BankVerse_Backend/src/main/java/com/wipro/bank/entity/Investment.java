package com.wipro.bank.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String fundName;

    private String fundType; // EQUITY, DEBT, HYBRID, SIP

    private BigDecimal investedAmount;

    private BigDecimal currentValue;

    private Double returnPercentage;

    private String riskCategory; // LOW, MEDIUM, HIGH

    private LocalDateTime investedAt;

    @PrePersist
    protected void onCreate() {
        investedAt = LocalDateTime.now();
    }
}