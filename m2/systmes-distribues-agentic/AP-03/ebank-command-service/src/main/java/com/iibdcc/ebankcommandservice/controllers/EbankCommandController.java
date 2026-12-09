package com.iibdcc.ebankcommandservice.controllers;

import jakarta.validation.Valid;
import com.iibdcc.ebankcommandservice.commands.ChangeAccountStatusCommand;
import com.iibdcc.ebankcommandservice.commands.CreateAccountCommand;
import com.iibdcc.ebankcommandservice.commands.CreditAccountCommand;
import com.iibdcc.ebankcommandservice.commands.DebitAccountCommand;
import com.iibdcc.ebankcommandservice.dtos.ChangeAccountStatusRequestDTO;
import com.iibdcc.ebankcommandservice.dtos.CreateAccountRequestDTO;
import com.iibdcc.ebankcommandservice.dtos.CreditAccountRequestDTO;
import com.iibdcc.ebankcommandservice.dtos.DebitAccountRequestDTO;
import com.iibdcc.ebankcommandservice.dtos.EventStoreEntry;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventhandling.DomainEventMessage;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/command/accounts")
public class EbankCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public EbankCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> createAccount(@Valid @RequestBody CreateAccountRequestDTO request) {
        String accountId = UUID.randomUUID().toString();
        return commandGateway.<String>send(new CreateAccountCommand(
            accountId, request.initialBalance(), request.currency()));
    }

    @PostMapping("/credit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> creditAccount(@Valid @RequestBody CreditAccountRequestDTO request) {
        return commandGateway.<Void>send(new CreditAccountCommand(
                request.accountId(), request.amount(), request.currency()))
                .thenApply(ignored -> request.accountId());
    }

    @PostMapping("/debit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> debitAccount(@Valid @RequestBody DebitAccountRequestDTO request) {
        return commandGateway.<Void>send(new DebitAccountCommand(
                request.accountId(), request.amount(), request.currency()))
                .thenApply(ignored -> request.accountId());
    }

    @PatchMapping("/changeStatus")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> changeAccountStatus(@Valid @RequestBody ChangeAccountStatusRequestDTO request) {
        return commandGateway.<Void>send(new ChangeAccountStatusCommand(
                request.accountId(), request.status()))
                .thenApply(ignored -> request.accountId());
    }

    @GetMapping("/eventStore/{accountId}")
    public List<EventStoreEntry> eventStore(@PathVariable String accountId) {
        try (var events = eventStore.readEvents(accountId).asStream()) {
            return events.map(this::toEventStoreEntry).toList();
        }
    }

    private EventStoreEntry toEventStoreEntry(DomainEventMessage<?> event) {
        return new EventStoreEntry(
                event.getIdentifier(),
                event.getAggregateIdentifier(),
                event.getSequenceNumber(),
                event.getTimestamp(),
                event.getPayloadType().getSimpleName(),
                event.getPayload()
        );
    }
}
