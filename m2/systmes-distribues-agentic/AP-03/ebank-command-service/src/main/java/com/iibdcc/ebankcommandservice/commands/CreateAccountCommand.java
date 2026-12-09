package com.iibdcc.ebankcommandservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record CreateAccountCommand(
        @TargetAggregateIdentifier String accountId, double initialBalance, String currency
) { }
