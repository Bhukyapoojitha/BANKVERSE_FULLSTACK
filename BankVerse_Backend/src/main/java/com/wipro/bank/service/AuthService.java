package com.wipro.bank.service;

import com.wipro.bank.dto.*;


public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse verifyOtp(String email, String otp);
}