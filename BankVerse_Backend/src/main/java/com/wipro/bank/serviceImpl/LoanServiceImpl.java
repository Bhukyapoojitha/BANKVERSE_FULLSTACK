package com.wipro.bank.serviceImpl;


import com.wipro.bank.ai.LoanPredictionModel;
import com.wipro.bank.dto.*;
import com.wipro.bank.entity.*;
import com.wipro.bank.enums.LoanStatus;
import com.wipro.bank.exception.ResourceNotFoundException;
import com.wipro.bank.repository.*;
import com.wipro.bank.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoanServiceImpl implements LoanService {

    private final LoanApplicationRepository loanRepository;
    private final UserRepository userRepository;
    private final LoanPredictionModel loanPredictionModel;

    @Override
    public LoanResponse applyForLoan(String userEmail, LoanRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        double eligibilityScore = loanPredictionModel.predict(
                request.getCreditScore(),
                request.getAnnualIncome(),
                request.getRequestedAmount().doubleValue(),
                request.getExistingEmi()
        );

        LoanStatus status = eligibilityScore >= 0.6 ? LoanStatus.APPROVED : LoanStatus.REJECTED;
        double interestRate = calculateInterestRate(request.getCreditScore());
        double emi = calculateEmi(request.getRequestedAmount().doubleValue(), interestRate, request.getTenureMonths());

        LoanApplication loan = LoanApplication.builder()
                .user(user)
                .requestedAmount(request.getRequestedAmount())
                .tenureMonths(request.getTenureMonths())
                .purpose(request.getPurpose())
                .annualIncome(request.getAnnualIncome())
                .creditScore(request.getCreditScore())
                .existingEmi(request.getExistingEmi())
                .eligibilityScore(eligibilityScore)
                .status(status)
                .interestRate(interestRate)
                .emiAmount(emi)
                .rejectionReason(status == LoanStatus.REJECTED ? "Low eligibility score based on credit profile" : null)
                .build();

        loanRepository.save(loan);

        return LoanResponse.builder()
                .id(loan.getId())
                .requestedAmount(loan.getRequestedAmount())
                .tenureMonths(loan.getTenureMonths())
                .purpose(loan.getPurpose())
                .status(loan.getStatus().name())
                .eligibilityScore(eligibilityScore)
                .interestRate(interestRate)
                .emiAmount(emi)
                .rejectionReason(loan.getRejectionReason())
                .build();
    }

    @Override
    public List<LoanResponse> getLoansByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return loanRepository.findByUserId(user.getId())
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public double calculateEmi(double principal, double annualRate, int months) {
        double monthlyRate = annualRate / 12 / 100;
        return (principal * monthlyRate * Math.pow(1 + monthlyRate, months)) /
               (Math.pow(1 + monthlyRate, months) - 1);
    }

    private double calculateInterestRate(int creditScore) {
        if (creditScore >= 750) return 8.5;
        if (creditScore >= 700) return 10.5;
        if (creditScore >= 650) return 13.0;
        return 16.0;
    }

    private LoanResponse mapToResponse(LoanApplication loan) {
        return LoanResponse.builder()
                .id(loan.getId())
                .requestedAmount(loan.getRequestedAmount())
                .tenureMonths(loan.getTenureMonths())
                .purpose(loan.getPurpose())
                .status(loan.getStatus().name())
                .eligibilityScore(loan.getEligibilityScore())
                .interestRate(loan.getInterestRate())
                .emiAmount(loan.getEmiAmount())
                .build();
    }
}