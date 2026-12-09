package com.iibdcc.ebank.events;

public record AccountCreditedEvent(
        String accountId,
        double amount,
        String currency
) { }
