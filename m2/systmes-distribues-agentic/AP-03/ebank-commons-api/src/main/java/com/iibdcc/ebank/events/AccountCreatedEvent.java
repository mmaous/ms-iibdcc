package com.iibdcc.ebank.events;

import com.iibdcc.enums.AccountStatus;

public record AccountCreatedEvent(
        String accountId,
        double initialBalance,
        String currency,
        AccountStatus status
) { }
