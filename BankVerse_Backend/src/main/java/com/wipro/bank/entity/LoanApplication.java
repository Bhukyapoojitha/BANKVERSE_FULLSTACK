package com.wipro.bank.entity;

import com.wipro.bank.enums.LoanStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal requestedAmount;

    private Integer tenureMonths;

    private String purpose;

    private Double annualIncome;

    private Integer creditScore;

    private Double existingEmi;

    private Double eligibilityScore; // AI prediction score

    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    private String rejectionReason;

    private Double interestRate;

    private Double emiAmount;

    private LocalDateTime appliedAt;

    @PrePersist
    protected void onCreate() {
        appliedAt = LocalDateTime.now();
    }
}