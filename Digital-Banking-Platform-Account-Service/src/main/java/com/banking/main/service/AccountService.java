package com.banking.main.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.banking.main.dto.BalanceResponse;
import com.banking.main.dto.CreateAccountRequest;
import com.banking.main.dto.UpdateBalanceRequest;
import com.banking.main.entity.Account;
import com.banking.main.repository.AccountRepository;

import jakarta.transaction.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }


    // CREATE ACCOUNT
    public Account createAccount(CreateAccountRequest request) {

        Account account = new Account();
        account.setUserId(request.getUserId());
        account.setBalance(request.getBalance());

        return accountRepository.save(account);
    }


    // GET BALANCE
    public BalanceResponse getBalance(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        BalanceResponse response = new BalanceResponse();
        response.setAccountId(accountId);
        response.setBalance(account.getBalance());

        return response;
    }

    // DEBIT
    @Transactional
    public void debit(UpdateBalanceRequest request) {

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));

        accountRepository.save(account);
    }

    // CREDIT
    @Transactional
    public void credit(UpdateBalanceRequest request) {

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(request.getAmount()));

        accountRepository.save(account);
    }
}