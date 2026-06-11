package com.wipro.bank.serviceImpl;

import com.wipro.bank.dto.*;
import com.wipro.bank.entity.Account;
import com.wipro.bank.entity.User;
import com.wipro.bank.exception.ResourceNotFoundException;
import com.wipro.bank.repository.AccountRepository;
import com.wipro.bank.repository.UserRepository;
import com.wipro.bank.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    @Override
    public AccountResponse getAccountByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .ownerName(user.getFullName())
                .ownerEmail(user.getEmail())
                .build();
    }
}