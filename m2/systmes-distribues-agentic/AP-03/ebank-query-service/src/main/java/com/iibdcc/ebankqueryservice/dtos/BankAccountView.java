package com.iibdcc.ebankqueryservice.dtos;

import com.iibdcc.ebankqueryservice.entities.BankAccount;
import com.iibdcc.enums.AccountStatus;

import java.time.Instant;

public record BankAccountView(
        String accountId,
        double balance,
        String currency,
        AccountStatus status,
        Instant createdAt
) {
    public static BankAccountView from(BankAccount account) {
        return new BankAccountView(account.getAccountId(), account.getBalance(), account.getCurrency(),
                account.getStatus(), account.getCreatedAt());
    }
}
