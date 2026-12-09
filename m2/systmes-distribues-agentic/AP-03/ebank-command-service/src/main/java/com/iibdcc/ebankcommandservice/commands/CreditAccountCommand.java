package com.iibdcc.ebankcommandservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreditAccountCommand(
        @TargetAggregateIdentifier String accountId, double amount, String currency
) { }
