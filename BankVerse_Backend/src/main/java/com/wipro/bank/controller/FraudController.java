package com.wipro.bank.controller;

import com.wipro.bank.dto.*;
import com.wipro.bank.entity.FraudAlert;
import com.wipro.bank.exception.ResourceNotFoundException;
import com.wipro.bank.repository.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
@Tag(name = "Fraud Detection", description = "Fraud alerts and risk scores")
public class FraudController {

    private final FraudAlertRepository fraudAlertRepository;
    private final UserRepository userRepository;

    @GetMapping("/alerts")
    public ResponseEntity<ApiResponse<List<FraudAlertResponse>>> getMyAlerts(
            @AuthenticationPrincipal UserDetails userDetails) {
        var user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<FraudAlertResponse> alerts = fraudAlertRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Alerts retrieved", alerts));
    }

    private FraudAlertResponse mapToResponse(FraudAlert alert) {
        return FraudAlertResponse.builder()
                .id(alert.getId())
                .riskLevel(alert.getRiskLevel().name())
                .alertReason(alert.getAlertReason())
                .riskScore(alert.getRiskScore())
                .resolved(alert.isResolved())
                .createdAt(alert.getCreatedAt())
                .build();
    }
}