package com.wipro.bank.controller;

import com.wipro.bank.entity.Investment;
import com.wipro.bank.service.InvestmentService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/investments")
@RequiredArgsConstructor
public class InvestmentController {

    private final InvestmentService investmentService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Investment>> getInvestmentsByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                investmentService.getInvestmentsByUserId(userId));
    }

    @GetMapping("/total/{userId}")
    public ResponseEntity<Double> getTotalInvestment(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                investmentService.getTotalInvestedByUserId(userId));
    }
}