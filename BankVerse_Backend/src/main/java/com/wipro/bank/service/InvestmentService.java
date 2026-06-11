package com.wipro.bank.service;

import com.wipro.bank.entity.Investment;

import java.util.List;

public interface InvestmentService {

    List<Investment> getInvestmentsByUserId(Long userId);

    Double getTotalInvestedByUserId(Long userId);
}