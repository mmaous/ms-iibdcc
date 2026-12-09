package com.iibdcc.ebankcommandservice.aggregates;

import com.iibdcc.ebank.events.AccountCreatedEvent;
import com.iibdcc.ebank.events.AccountCreditedEvent;
import com.iibdcc.ebank.events.AccountDebitedEvent;
import com.iibdcc.ebank.events.AccountStatusChangedEvent;
import com.iibdcc.ebankcommandservice.commands.ChangeAccountStatusCommand;
import com.iibdcc.ebankcommandservice.commands.CreateAccountCommand;
import com.iibdcc.ebankcommandservice.commands.CreditAccountCommand;
import com.iibdcc.ebankcommandservice.commands.DebitAccountCommand;
import com.iibdcc.enums.AccountStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Objects;

@Aggregate
public class AccountAggregate {
    private static final Logger log = LoggerFactory.getLogger(AccountAggregate.class);

    @AggregateIdentifier
    private String accountId;
    private double balance;
    private String currency;
    private AccountStatus status;

    // Axon requires a no-argument constructor to rehydrate the aggregate from events.
    public AccountAggregate() { }

    @CommandHandler
    public AccountAggregate(CreateAccountCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (!Double.isFinite(command.initialBalance()) || command.initialBalance() <= 0) {
            throw new IllegalArgumentException("Initial balance must be greater than zero");
        }
        String normalizedCurrency = normalizeCurrency(command.currency());
        log.info("CreateAccountCommand received for account {}", command.accountId());
        AggregateLifecycle.apply(new AccountCreatedEvent(
                command.accountId(), command.initialBalance(), normalizedCurrency, AccountStatus.CREATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        validateOperation(command.accountId(), command.amount(), command.currency());
        requireActivated();
        requireMatchingCurrency(command.currency());
        AggregateLifecycle.apply(new AccountCreditedEvent(accountId, command.amount(), currency));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        validateOperation(command.accountId(), command.amount(), command.currency());
        requireActivated();
        requireMatchingCurrency(command.currency());
        if (balance < command.amount()) {
            throw new IllegalArgumentException("Balance not sufficient");
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(accountId, command.amount(), currency));
    }

    @CommandHandler
    public void handle(ChangeAccountStatusCommand command) {
        Objects.requireNonNull(command.status(), "Account status is required");
        if (status == command.status()) {
            throw new IllegalArgumentException("Account is already in this state: " + command.status());
        }
        AggregateLifecycle.apply(new AccountStatusChangedEvent(accountId, command.status()));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        this.accountId = event.accountId();
        this.balance = event.initialBalance();
        this.currency = event.currency();
        this.status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) {
        this.balance += event.amount();
    }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) {
        this.balance -= event.amount();
    }

    @EventSourcingHandler
    public void on(AccountStatusChangedEvent event) {
        this.status = event.newStatus();
    }

    private void requireActivated() {
        if (status != AccountStatus.ACTIVATED) {
            throw new IllegalArgumentException("Account is not activated");
        }
    }

    private void requireMatchingCurrency(String requestedCurrency) {
        if (!currency.equalsIgnoreCase(requestedCurrency)) {
            throw new IllegalArgumentException("Transaction currency must match account currency (" + currency + ")");
        }
    }

    private static void validateOperation(String requestedAccountId, double amount, String requestedCurrency) {
        if (requestedAccountId == null || requestedAccountId.isBlank()) {
            throw new IllegalArgumentException("Account ID is required");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero");
        }
        normalizeCurrency(requestedCurrency);
    }

    private static String normalizeCurrency(String currency) {
        if (currency == null || !currency.matches("[A-Za-z]{3}")) {
            throw new IllegalArgumentException("Currency must be a 3-letter ISO code");
        }
        return currency.toUpperCase(Locale.ROOT);
    }
}
