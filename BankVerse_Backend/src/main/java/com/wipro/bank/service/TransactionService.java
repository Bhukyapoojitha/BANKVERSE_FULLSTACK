package com.wipro.bank.service;

import com.wipro.bank.dto.*;
import java.util.List;

public interface TransactionService {
    TransactionResponse processTransaction(String email, TransactionRequest request);
    List<TransactionResponse> getTransactionHistory(String email);
}
