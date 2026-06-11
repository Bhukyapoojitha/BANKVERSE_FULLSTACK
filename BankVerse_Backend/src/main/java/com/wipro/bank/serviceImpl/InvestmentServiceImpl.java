package com.wipro.bank.serviceImpl;

import com.wipro.bank.entity.Investment;
import com.wipro.bank.repository.InvestmentRepository;
import com.wipro.bank.service.InvestmentService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InvestmentServiceImpl implements InvestmentService {

    private final InvestmentRepository investmentRepository;

    @Override
    public List<Investment> getInvestmentsByUserId(Long userId) {

        return investmentRepository.findByUserId(userId);
    }

    @Override
    public Double getTotalInvestedByUserId(Long userId) {

        Double total = investmentRepository.getTotalInvestedByUserId(userId);

        return total != null ? total : 0.0;
    }
}
