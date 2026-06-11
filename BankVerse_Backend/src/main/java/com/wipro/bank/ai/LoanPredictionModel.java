package com.wipro.bank.ai;


import org.springframework.stereotype.Component;

@Component
public class LoanPredictionModel {

    /**
     * Weighted scoring model for loan eligibility
     * Returns a score between 0.0 (not eligible) and 1.0 (highly eligible)
     */
    public double predict(int creditScore, double annualIncome,
                          double requestedAmount, double existingEmi) {
        double score = 0.0;

        // Credit score weight (40%)
        if (creditScore >= 750) score += 0.40;
        else if (creditScore >= 700) score += 0.30;
        else if (creditScore >= 650) score += 0.20;
        else if (creditScore >= 600) score += 0.10;

        // Income-to-loan ratio weight (35%)
        double incomeRatio = annualIncome / requestedAmount;
        if (incomeRatio >= 3.0) score += 0.35;
        else if (incomeRatio >= 2.0) score += 0.25;
        else if (incomeRatio >= 1.5) score += 0.15;

        // Debt-to-income ratio weight (25%)
        double monthlyIncome = annualIncome / 12;
        double debtRatio = existingEmi / monthlyIncome;
        if (debtRatio <= 0.2) score += 0.25;
        else if (debtRatio <= 0.35) score += 0.15;
        else if (debtRatio <= 0.5) score += 0.05;

        return Math.min(score, 1.0);
    }
}