package com.iibdcc.ebank.events;

import com.iibdcc.enums.AccountStatus;

public record AccountStatusChangedEvent(
        String accountId,
        AccountStatus newStatus
) { }
