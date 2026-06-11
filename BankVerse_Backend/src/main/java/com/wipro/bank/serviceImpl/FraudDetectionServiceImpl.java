package com.wipro.bank.serviceImpl;



import org.springframework.stereotype.Service;

import com.wipro.bank.service.FraudDetectionService;

@Service
public class FraudDetectionServiceImpl implements FraudDetectionService {

    @Override
    public boolean isFraudulent(double amount) {

        // Fraud rules
        if (amount <= 0) {
            return true;
        }

        if (amount > 100000) {
            return true;
        }

        return false;
    }
}
