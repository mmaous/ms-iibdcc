package com.iibdcc.ebankcommandservice.commands;

import org.axonframework.modelling.command.TargetAggregateIdentifier;
import com.iibdcc.enums.AccountStatus;

public record ChangeAccountStatusCommand(
        @TargetAggregateIdentifier String accountId, AccountStatus status
) { }
