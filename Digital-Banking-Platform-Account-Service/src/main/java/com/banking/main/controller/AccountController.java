package com.banking.main.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.banking.main.dto.BalanceResponse;
import com.banking.main.dto.CreateAccountRequest;
import com.banking.main.dto.UpdateBalanceRequest;
import com.banking.main.entity.Account;
import com.banking.main.service.AccountService;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // CREATE ACCOUNT
    @PostMapping("/create")
    public ResponseEntity<Account> createAccount(@RequestBody CreateAccountRequest request) {
        return ResponseEntity.ok(accountService.createAccount(request));
    }

    // GET BALANCE
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponse> getBalance(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getBalance(id));
    }

    // INTERNAL: DEBIT
    @PostMapping("/debit")
    public ResponseEntity<String> debit(@RequestBody UpdateBalanceRequest request) {
        accountService.debit(request);
        return ResponseEntity.ok("Debited successfully");
    }

    // INTERNAL: CREDIT
    @PostMapping("/credit")
    public ResponseEntity<String> credit(@RequestBody UpdateBalanceRequest request) {
        accountService.credit(request);
        return ResponseEntity.ok("Credited successfully");
    }
}

