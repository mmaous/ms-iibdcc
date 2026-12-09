package com.iibdcc.ebankqueryservice.dtos;

import com.iibdcc.ebankqueryservice.entities.AccountTransaction;
import com.iibdcc.ebankqueryservice.entities.TransactionType;

import java.time.Instant;

public record AccountTransactionView(
        String id,
        String accountId,
        Instant timestamp,
        double amount,
        String currency,
        TransactionType type
) {
    public static AccountTransactionView from(AccountTransaction transaction) {
        return new AccountTransactionView(
                transaction.getId(),
                transaction.getBankAccount().getAccountId(),
                transaction.getTimestamp(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getType()
        );
    }
}
