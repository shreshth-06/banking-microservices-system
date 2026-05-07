package com.banking.main.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.banking.main.dto.TransferRequest;
import com.banking.main.entity.Transaction;
import com.banking.main.service.TransactionService;
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // TRANSFER
    @PostMapping("/transfer")
    public ResponseEntity<String> transfer(@RequestBody TransferRequest request) {
        String response = transactionService.transfer(request);
        return ResponseEntity.ok(response);
    }

    // DEPOSIT
    @PostMapping("/deposit")
    public ResponseEntity<String> deposit(@RequestParam Long accountId,
                                          @RequestParam BigDecimal amount) {
    	String response = transactionService.deposit(accountId, amount);
    	 return ResponseEntity.ok(response);
    }

    // WITHDRAW
    @PostMapping("/withdraw")
    public ResponseEntity<String> withdraw(@RequestParam Long accountId,
                                           @RequestParam BigDecimal amount) {
    	String response = transactionService.withdraw(accountId, amount);
    	 return ResponseEntity.ok(response);
    }
}