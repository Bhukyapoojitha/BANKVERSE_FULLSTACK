package com.wipro.bank.repository;

import com.wipro.bank.entity.Transaction;
import com.wipro.bank.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDateTime;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId AND t.createdAt >= :from")
    List<Transaction> findRecentByAccountId(Long accountId, LocalDateTime from);

    List<Transaction> findByAccountIdAndStatus(Long accountId, TransactionStatus status);

    @Query("SELECT t FROM Transaction t WHERE t.riskScore > :threshold")
    List<Transaction> findHighRiskTransactions(Double threshold);
}