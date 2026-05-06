package com.banking.main.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import com.banking.main.client.AccountClient;
import com.banking.main.dto.BalanceUpdateRequest;
import com.banking.main.dto.TransferRequest;
import com.banking.main.entity.Transaction;
import com.banking.main.repository.TransactionRepository;

import jakarta.transaction.Transactional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountClient accountClient;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountClient accountClient) {
        this.transactionRepository = transactionRepository;
        this.accountClient = accountClient;
    }

    // =========================
    // 🔁 TRANSFER
    // =========================
    @Transactional
    public void transfer(TransferRequest request) {

        if (transactionRepository.existsByReferenceId(request.getReferenceId())) {
            throw new RuntimeException("Duplicate transaction");
        }

        try {
            // 🔥 Debit first
            accountClient.debit(new BalanceUpdateRequest(
                    request.getFromAccount(),
                    request.getAmount()
            ));

            // 🔥 Credit next
            accountClient.credit(new BalanceUpdateRequest(
                    request.getToAccount(),
                    request.getAmount()
            ));

            saveTransaction(request, "TRANSFER", "SUCCESS");

        } catch (Exception ex) {

            // ❗ Basic failure handling
            saveTransaction(request, "TRANSFER", "FAILED");

            throw new RuntimeException("Transaction failed");
        }
    }

    // =========================
    // 💰 DEPOSIT
    // =========================
    @Transactional
    public void deposit(Long accountId, BigDecimal amount) {

        accountClient.credit(new BalanceUpdateRequest(accountId, amount));

        saveTransaction(null, accountId, amount, "DEPOSIT", "SUCCESS");
    }

    // =========================
    // 💸 WITHDRAW
    // =========================
    @Transactional
    public void withdraw(Long accountId, BigDecimal amount) {

        accountClient.debit(new BalanceUpdateRequest(accountId, amount));

        saveTransaction(accountId, null, amount, "WITHDRAW", "SUCCESS");
    }

    // =========================
    // HELPER
    // =========================
    private void saveTransaction(TransferRequest request,
                                 String type,
                                 String status) {

        Transaction txn = new Transaction();
        txn.setFromAccount(request.getFromAccount());
        txn.setToAccount(request.getToAccount());
        txn.setAmount(request.getAmount());
        txn.setReferenceId(request.getReferenceId());
        txn.setType(type);
        txn.setStatus(status);
        txn.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(txn);
    }

    private void saveTransaction(Long from,
                                 Long to,
                                 BigDecimal amount,
                                 String type,
                                 String status) {

        Transaction txn = new Transaction();
        txn.setFromAccount(from);
        txn.setToAccount(to);
        txn.setAmount(amount);
        txn.setReferenceId(UUID.randomUUID().toString());
        txn.setType(type);
        txn.setStatus(status);
        txn.setCreatedAt(LocalDateTime.now());

        transactionRepository.save(txn);
    }
}