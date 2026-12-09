package com.iibdcc.ebankqueryservice.controllers;

import com.iibdcc.ebankqueryservice.dtos.AccountStatementResponse;
import com.iibdcc.ebankqueryservice.dtos.AccountTransactionView;
import com.iibdcc.ebankqueryservice.dtos.BankAccountsResponse;
import com.iibdcc.ebankqueryservice.dtos.BankAccountView;
import com.iibdcc.ebankqueryservice.queries.GetAccountById;
import com.iibdcc.ebankqueryservice.queries.GetAccountStatement;
import com.iibdcc.ebankqueryservice.queries.GetAllAccounts;
import com.iibdcc.ebankqueryservice.queries.WatchAccountOperationsQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.modelling.saga.ResourceInjector;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/query/accounts")
public class AccountQueryController {
    private final ResourceInjector resourceInjector;
    private QueryGateway queryGateway;

    public AccountQueryController(QueryGateway queryGateway, ResourceInjector resourceInjector) {
        this.queryGateway = queryGateway;
        this.resourceInjector = resourceInjector;
    }

    @GetMapping("/all")
    public CompletableFuture<List<BankAccountView>> allAccounts() {
        return queryGateway.query(new GetAllAccounts(),
                        ResponseTypes.instanceOf(BankAccountsResponse.class))
                .thenApply(BankAccountsResponse::accounts);
    }

    @GetMapping("/{accountId}")
    public BankAccountView accountById(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountById(accountId),
                ResponseTypes.instanceOf(BankAccountView.class)).join();
    }

    @GetMapping("/{accountId}/statement")
    public List<AccountTransactionView> accountStatement(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountStatement(accountId),
                ResponseTypes.instanceOf(AccountStatementResponse.class))
                .join()
                .transactions();
    }

    @GetMapping(value = "/{accountId}/watch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountTransactionView> watchAccount(@PathVariable String accountId) {
        SubscriptionQueryResult<AccountStatementResponse, AccountTransactionView> subscription =
                queryGateway.subscriptionQuery(
                        new WatchAccountOperationsQuery(accountId),
                        ResponseTypes.instanceOf(AccountStatementResponse.class),
                        ResponseTypes.instanceOf(AccountTransactionView.class)
                );

        return Mono.fromFuture(subscription.initialResult().toFuture())
                .flatMapMany(response -> Flux.fromIterable(response.transactions()))
                .concatWith(Flux.from(subscription.updates()))
                .doFinally(signal -> subscription.close());
    }
}
