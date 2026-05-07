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

import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class TransactionService {

	private final TransactionRepository transactionRepository;

	private final AccountClient accountClient;

	public TransactionService(TransactionRepository transactionRepository, AccountClient accountClient) {
		this.transactionRepository = transactionRepository;
		this.accountClient = accountClient;
	}

	// TRANSFER
	@Retry(name = "accountService", fallbackMethod = "transferFallback")
	@CircuitBreaker(name = "accountService", fallbackMethod = "transferFallback")
	@RateLimiter(name = "accountService", fallbackMethod = "transferFallback")
	@Bulkhead(name = "accountService", fallbackMethod = "transferFallback")
	public String transfer(TransferRequest request) {

		System.out.println("Starting transfer");
		System.out.println(accountClient.getClass());
		
		if (transactionRepository.existsByReferenceId(request.getReferenceId())) {
			throw new RuntimeException("Duplicate transaction");
		}

		System.out.println("Calling account service: DEBIT");
		accountClient.debit(new BalanceUpdateRequest(request.getFromAccount(), request.getAmount()));

		System.out.println("Debit call completed");

		System.out.println("Calling account service: CREDIT");
		accountClient.credit(new BalanceUpdateRequest(request.getToAccount(), request.getAmount()));

		System.out.println("Credit call completed");

		saveTransaction(request, "TRANSFER", "SUCCESS");

		System.out.println("Transfer successful");

		return "Transfer successful";
	}

	public String transferFallback(TransferRequest request, Throwable ex) {

		saveTransaction(request, "TRANSFER", "FAILED");

		return "Transaction failed (fallback triggered)";
	}

	// DEPOSIT
	@Retry(name = "accountService", fallbackMethod = "depositFallback")
	@RateLimiter(name = "accountService", fallbackMethod = "depositFallback")
	@Bulkhead(name = "accountService", fallbackMethod = "depositFallback")
	@CircuitBreaker(name = "accountService", fallbackMethod = "depositFallback")
	public String deposit(Long accountId, BigDecimal amount) {

		accountClient.credit(new BalanceUpdateRequest(accountId, amount));

		saveTransaction(null, accountId, amount, "DEPOSIT", "SUCCESS");

		return "Deposit successful";
	}

	public String depositFallback(Long accountId, BigDecimal amount, Throwable ex) {

		saveTransaction(null, accountId, amount, "DEPOSIT", "FAILED");

		return "Deposit failed (fallback)";
	}

	// WITHDRAW
	@Retry(name = "accountService", fallbackMethod = "withdrawFallback")
	@RateLimiter(name = "accountService", fallbackMethod = "withdrawFallback")
	@Bulkhead(name = "accountService", fallbackMethod = "withdrawFallback")
	@CircuitBreaker(name = "accountService", fallbackMethod = "withdrawFallback")
	public String withdraw(Long accountId, BigDecimal amount) {

		accountClient.debit(new BalanceUpdateRequest(accountId, amount));

		saveTransaction(accountId, null, amount, "WITHDRAW", "SUCCESS");

		return "Withdraw successful";

	}

	public String withdrawFallback(Long accountId, BigDecimal amount, Throwable ex) {

		saveTransaction(accountId, null, amount, "WITHDRAW", "FAILED");

		return "Withdraw failed (fallback)";
	}

	// HELPER
	private void saveTransaction(TransferRequest request, String type, String status) {

		Transaction txn = new Transaction();

		if (request != null) {
			txn.setFromAccount(request.getFromAccount());
			txn.setToAccount(request.getToAccount());
			txn.setAmount(request.getAmount());
			txn.setReferenceId(request.getReferenceId());
		}

		txn.setType(type);
		txn.setStatus(status);
		txn.setCreatedAt(LocalDateTime.now());

		transactionRepository.save(txn);
	}

	private void saveTransaction(Long from, Long to, BigDecimal amount, String type, String status) {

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