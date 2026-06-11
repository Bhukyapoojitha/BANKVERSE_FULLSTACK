package com.wipro.bank.service;

import com.wipro.bank.dto.*;

public interface AccountService {
    AccountResponse getAccountByEmail(String email);
}
