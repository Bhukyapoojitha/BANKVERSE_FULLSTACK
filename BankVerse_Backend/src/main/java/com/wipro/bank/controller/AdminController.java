package com.wipro.bank.controller;

import com.wipro.bank.dto.*;
import com.wipro.bank.repository.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin analytics and management")
public class AdminController {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final LoanApplicationRepository loanRepository;

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        Map<String, Object> analytics = Map.of(
                "totalUsers", userRepository.count(),
                "totalTransactions", transactionRepository.count(),
                "unresolvedFraudAlerts", fraudAlertRepository.findByResolved(false).size(),
                "totalLoanApplications", loanRepository.count()
        );
        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved", analytics));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<?>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success("Users retrieved", userRepository.findAll()));
    }

    @GetMapping("/fraud-reports")
    public ResponseEntity<ApiResponse<?>> getAllFraudAlerts() {
        return ResponseEntity.ok(ApiResponse.success("Fraud reports retrieved",
                fraudAlertRepository.findAll()));
    }
}
