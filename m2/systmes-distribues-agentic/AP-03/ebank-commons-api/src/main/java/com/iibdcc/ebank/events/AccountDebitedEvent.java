package com.iibdcc.ebank.events;

public record AccountDebitedEvent(
        String accountId,
        double amount,
        String currency
) { }
