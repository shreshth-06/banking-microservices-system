package com.banking.main.dto;

import java.math.BigDecimal;
import java.math.BigDecimal;

public class UpdateBalanceRequest {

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

}