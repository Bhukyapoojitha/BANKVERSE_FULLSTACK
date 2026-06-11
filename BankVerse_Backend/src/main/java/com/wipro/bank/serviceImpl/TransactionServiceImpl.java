package com.wipro.bank.serviceImpl;


import com.wipro.bank.ai.FraudDetectionModel;
import com.wipro.bank.dto.*;

import com.wipro.bank.entity.*;
import com.wipro.bank.enums.*;
import com.wipro.bank.exception.*;
import com.wipro.bank.repository.*;
import com.wipro.bank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final FraudDetectionModel fraudDetectionModel;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public TransactionResponse processTransaction(String userEmail, TransactionRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        // Fraud detection
        double riskScore = fraudDetectionModel.calculateRiskScore(account, request.getAmount());

        if (riskScore > 0.85) {
            // Flag high-risk transaction
            Transaction flagged = Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .amount(request.getAmount())
                    .type(request.getType())
                    .status(TransactionStatus.FLAGGED)
                    .description(request.getDescription())
                    .riskScore(riskScore)
                    .account(account)
                    .build();
            transactionRepository.save(flagged);

            FraudAlert alert = FraudAlert.builder()
                    .transaction(flagged)
                    .user(user)
                    .riskLevel(RiskLevel.HIGH)
                    .riskScore(riskScore)
                    .alertReason("Unusual transaction amount or pattern detected")
                    .build();
            fraudAlertRepository.save(alert);

            throw new FraudDetectedException("Transaction flagged for suspicious activity");
        }

        // Process transaction
        switch (request.getType()) {
            case DEPOSIT -> account.setBalance(account.getBalance().add(request.getAmount()));
            case WITHDRAW -> {
                if (account.getBalance().compareTo(request.getAmount()) < 0)
                    throw new InsufficientFundsException("Insufficient funds");
                account.setBalance(account.getBalance().subtract(request.getAmount()));
            }
            case TRANSFER -> {
                if (account.getBalance().compareTo(request.getAmount()) < 0)
                    throw new InsufficientFundsException("Insufficient funds");
                Account receiver = accountRepository.findByAccountNumber(request.getReceiverAccountNumber())
                        .orElseThrow(() -> new ResourceNotFoundException("Receiver account not found"));
                account.setBalance(account.getBalance().subtract(request.getAmount()));
                receiver.setBalance(receiver.getBalance().add(request.getAmount()));
                accountRepository.save(receiver);
            }
        }

        accountRepository.save(account);

        Transaction transaction = Transaction.builder()
                .transactionId(UUID.randomUUID().toString())
                .amount(request.getAmount())
                .type(request.getType())
                .status(TransactionStatus.SUCCESS)
                .description(request.getDescription())
                .receiverAccountNumber(request.getReceiverAccountNumber())
                .riskScore(riskScore)
                .category(categorizeTransaction(request.getDescription()))
                .account(account)
                .build();

        transactionRepository.save(transaction);
        return mapToResponse(transaction);
    }

    @Override
    public List<TransactionResponse> getTransactionHistory(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        return transactionRepository.findByAccountIdOrderByCreatedAtDesc(account.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    private String categorizeTransaction(String description) {
        if (description == null) return "GENERAL";
        String d = description.toLowerCase();
        if (d.contains("food") || d.contains("restaurant") || d.contains("swiggy")) return "FOOD";
        if (d.contains("uber") || d.contains("ola") || d.contains("travel")) return "TRAVEL";
        if (d.contains("amazon") || d.contains("flipkart") || d.contains("shop")) return "SHOPPING";
        if (d.contains("netflix") || d.contains("spotify")) return "ENTERTAINMENT";
        return "GENERAL";
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .transactionId(t.getTransactionId())
                .amount(t.getAmount())
                .type(t.getType().name())
                .status(t.getStatus().name())
                .description(t.getDescription())
                .category(t.getCategory())
                .riskScore(t.getRiskScore())
                .createdAt(t.getCreatedAt())
                .build();
    }
}
