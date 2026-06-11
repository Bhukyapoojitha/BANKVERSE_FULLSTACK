package com.wipro.bank.controller;



import com.wipro.bank.dto.*;
import com.wipro.bank.service.TransactionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Deposit, Withdraw, Transfer")
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<TransactionResponse>> process(
            @Valid @RequestBody TransactionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        TransactionResponse response = transactionService.processTransaction(
                userDetails.getUsername(), request);
        return ResponseEntity.ok(ApiResponse.success("Transaction successful", response));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<TransactionResponse>>> getHistory(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<TransactionResponse> history = transactionService.getTransactionHistory(
                userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Transaction history retrieved", history));
    }
}
