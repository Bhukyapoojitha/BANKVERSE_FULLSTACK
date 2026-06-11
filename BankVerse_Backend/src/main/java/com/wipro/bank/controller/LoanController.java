package com.wipro.bank.controller;



import com.wipro.bank.dto.*;
import com.wipro.bank.service.LoanService;
import com.wipro.bank.serviceImpl.LoanServiceImpl;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Management", description = "Apply for loans, EMI calculator, AI eligibility")
public class LoanController {

    private final LoanService loanService;
    private final LoanServiceImpl loanServiceImpl;

    @PostMapping("/apply")
    public ResponseEntity<ApiResponse<LoanResponse>> apply(
            @Valid @RequestBody LoanRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        LoanResponse response = loanService.applyForLoan(userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Loan application submitted", response));
    }

    @GetMapping("/my-loans")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> getMyLoans(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<LoanResponse> loans = loanService.getLoansByUser(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Loans retrieved", loans));
    }

    @GetMapping("/emi-calculator")
    public ResponseEntity<ApiResponse<Map<String, Double>>> calculateEmi(
            @RequestParam double principal,
            @RequestParam double annualRate,
            @RequestParam int months) {
        double emi = loanServiceImpl.calculateEmi(principal, annualRate, months);
        return ResponseEntity.ok(ApiResponse.success("EMI calculated",
                Map.of("emi", emi, "totalPayment", emi * months,
                       "totalInterest", (emi * months) - principal)));
    }
}
