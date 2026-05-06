package com.banking.main.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.banking.main.dto.BalanceUpdateRequest;

@FeignClient(name = "account-service")
public interface AccountClient {

    @PostMapping("/accounts/debit")
    void debit(@RequestBody BalanceUpdateRequest request);

    @PostMapping("/accounts/credit")
    void credit(@RequestBody BalanceUpdateRequest request);
}