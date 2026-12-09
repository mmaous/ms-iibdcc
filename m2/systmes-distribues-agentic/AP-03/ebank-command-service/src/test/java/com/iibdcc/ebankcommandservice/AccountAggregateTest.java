package com.iibdcc.ebankcommandservice;

import com.iibdcc.ebank.events.AccountCreatedEvent;
import com.iibdcc.ebank.events.AccountCreditedEvent;
import com.iibdcc.ebank.events.AccountStatusChangedEvent;
import com.iibdcc.enums.AccountStatus;
import com.iibdcc.ebankcommandservice.aggregates.AccountAggregate;
import com.iibdcc.ebankcommandservice.commands.CreateAccountCommand;
import com.iibdcc.ebankcommandservice.commands.CreditAccountCommand;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AccountAggregateTest {
    private AggregateTestFixture<AccountAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(AccountAggregate.class);
    }

    @Test
    void createsAnAccountWithCreatedStatus() {
        fixture.givenNoPriorActivity()
                .when(new CreateAccountCommand("account-1", 1000.0, "MAD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountCreatedEvent("account-1", 1000.0, "MAD", AccountStatus.CREATED));
    }

    @Test
    void creditsAnActivatedAccount() {
        fixture.given(
                        new AccountCreatedEvent("account-1", 1000.0, "MAD", AccountStatus.CREATED),
                        new AccountStatusChangedEvent("account-1", AccountStatus.ACTIVATED))
                .when(new CreditAccountCommand("account-1", 250.0, "MAD"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new AccountCreditedEvent("account-1", 250.0, "MAD"));
    }

    @Test
    void rejectsCreditWhenAccountIsNotActivated() {
        fixture.given(new AccountCreatedEvent("account-1", 1000.0, "MAD", AccountStatus.CREATED))
                .when(new CreditAccountCommand("account-1", 250.0, "MAD"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }
}
