package com.wipro.bank.dto;


import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class LoanRequest {

    @NotNull
    @DecimalMin("10000")
    private BigDecimal requestedAmount;

    @NotNull
    @Min(6)
    @Max(360)
    private Integer tenureMonths;

    @NotBlank
    private String purpose;

    @NotNull
    @Min(0)
    private Double annualIncome;

    @NotNull
    @Min(300)
    @Max(900)
    private Integer creditScore;

    private Double existingEmi = 0.0;
}
