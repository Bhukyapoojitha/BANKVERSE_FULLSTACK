package com.wipro.bank.service;

import com.wipro.bank.dto.*;

import java.util.List;

public interface LoanService {
    LoanResponse applyForLoan(String email, LoanRequest request);
    List<LoanResponse> getLoansByUser(String email);
}
