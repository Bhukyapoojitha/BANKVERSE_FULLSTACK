package com.wipro.bank.controller;

import com.wipro.bank.dto.*;
import com.wipro.bank.service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Account", description = "Account information and balance")
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<AccountResponse>> getMyAccount(
            @AuthenticationPrincipal UserDetails userDetails) {
        AccountResponse account = accountService.getAccountByEmail(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Account retrieved", account));
    }
}
