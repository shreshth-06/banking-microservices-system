package com.banking.main.dto;

import java.math.BigDecimal;

public class BalanceUpdateRequest {
	private Long accountId;
	private BigDecimal amount;

	public Long getAccountId() {
		return accountId;
	}

	public void setAccountId(Long accountId) {
		this.accountId = accountId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BalanceUpdateRequest(Long accountId, BigDecimal amount) {
	
		this.accountId = accountId;
		this.amount = amount;
	}
	
	
	
	

}
