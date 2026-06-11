package com.wipro.bank.serviceImpl;


import com.wipro.bank.dto.*;

import com.wipro.bank.entity.*;
import com.wipro.bank.enums.Role;
import com.wipro.bank.exception.ResourceNotFoundException;
import com.wipro.bank.repository.*;
import com.wipro.bank.security.JwtTokenProvider;
import com.wipro.bank.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final JavaMailSender mailSender;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.CUSTOMER)
                .mfaEnabled(true)
                .verified(false)
                .build();

        userRepository.save(user);

        // Create bank account
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .balance(java.math.BigDecimal.ZERO)
                .accountType("SAVINGS")
                .user(user)
                .build();

        accountRepository.save(account);
        sendOtp(user);

        return AuthResponse.builder()
                .email(user.getEmail())
                .fullName(user.getFullName())
                .mfaRequired(true)
                .message("Registration successful. Please verify your email with OTP.")
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.isMfaEnabled()) {
            sendOtp(user);
            return AuthResponse.builder()
                    .email(user.getEmail())
                    .mfaRequired(true)
                    .message("OTP sent to your email")
                    .build();
        }

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return buildAuthResponse(user, token);
    }

    @Override
    public AuthResponse verifyOtp(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getOtpCode() == null || !user.getOtpCode().equals(otp)) {
            throw new RuntimeException("Invalid OTP");
        }

        if (LocalDateTime.now().isAfter(user.getOtpExpiry())) {
            throw new RuntimeException("OTP expired");
        }

        user.setVerified(true);
        user.setOtpCode(null);
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return buildAuthResponse(user, token);
    }

    private void sendOtp(User user) {
        String otp = String.format("%06d", new Random().nextInt(999999));
        user.setOtpCode(otp);
        user.setOtpExpiry(LocalDateTime.now().plusMinutes(10));
        userRepository.save(user);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("BankVerse – Your OTP Code");
        message.setText("Your OTP is: " + otp + "\nValid for 10 minutes.");
        mailSender.send(message);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .mfaRequired(false)
                .message("Login successful")
                .build();
    }

    private String generateAccountNumber() {
        return "FG" + System.currentTimeMillis();
    }
}


