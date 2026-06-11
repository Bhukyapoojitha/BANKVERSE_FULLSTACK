package com.wipro.bank.ai;

import com.wipro.bank.entity.Account;
import com.wipro.bank.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FraudDetectionModel {

    private final TransactionRepository transactionRepository;

    /**
     * Rule-based + statistical fraud scoring
     * Returns a risk score between 0.0 (safe) and 1.0 (high risk)
     */
    public double calculateRiskScore(Account account, BigDecimal amount) {
        double score = 0.0;

        // Rule 1: Amount exceeds 50% of current balance
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            double ratio = amount.doubleValue() / account.getBalance().doubleValue();
            if (ratio > 0.5) score += 0.3;
            if (ratio > 0.9) score += 0.3;
        }

        // Rule 2: Multiple transactions in last 5 minutes
        List<?> recentTx = transactionRepository.findRecentByAccountId(
                account.getId(), LocalDateTime.now().minusMinutes(5));
        if (recentTx.size() > 3) score += 0.2;
        if (recentTx.size() > 5) score += 0.2;

        // Rule 3: Very large amount
        if (amount.compareTo(new BigDecimal("100000")) > 0) score += 0.2;
        if (amount.compareTo(new BigDecimal("500000")) > 0) score += 0.2;

        return Math.min(score, 1.0);
    }
}
