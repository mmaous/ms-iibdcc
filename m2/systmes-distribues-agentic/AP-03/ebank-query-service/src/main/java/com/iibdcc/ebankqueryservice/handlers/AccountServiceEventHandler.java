package com.iibdcc.ebankqueryservice.handlers;

import com.iibdcc.ebank.events.AccountCreatedEvent;
import com.iibdcc.ebank.events.AccountCreditedEvent;
import com.iibdcc.ebank.events.AccountDebitedEvent;
import com.iibdcc.ebank.events.AccountStatusChangedEvent;
import com.iibdcc.ebankqueryservice.dtos.AccountStatementResponse;
import com.iibdcc.ebankqueryservice.dtos.AccountTransactionView;
import com.iibdcc.ebankqueryservice.dtos.BankAccountsResponse;
import com.iibdcc.ebankqueryservice.dtos.BankAccountView;
import com.iibdcc.ebankqueryservice.entities.AccountTransaction;
import com.iibdcc.ebankqueryservice.entities.BankAccount;
import com.iibdcc.ebankqueryservice.entities.TransactionType;
import com.iibdcc.ebankqueryservice.queries.GetAccountById;
import com.iibdcc.ebankqueryservice.queries.GetAccountStatement;
import com.iibdcc.ebankqueryservice.queries.GetAllAccounts;
import com.iibdcc.ebankqueryservice.queries.WatchAccountOperationsQuery;
import com.iibdcc.ebankqueryservice.repository.AccountRepository;
import com.iibdcc.ebankqueryservice.repository.TransactionRepository;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@ProcessingGroup("account-projection")
public class AccountServiceEventHandler {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountServiceEventHandler(AccountRepository accountRepository,
                                      TransactionRepository transactionRepository,
                                      QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> eventMessage) {
        BankAccount account = BankAccount.builder()
                .accountId(event.accountId())
                .balance(event.initialBalance())
                .createdAt(eventMessage.getTimestamp())
                .status(event.status())
                .currency(event.currency())
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<?> eventMessage) {
        BankAccount account = getAccountForProjection(event.accountId());
        account.setBalance(account.getBalance() + event.amount());
        accountRepository.save(account);
        publishOperation(event.accountId(), event.amount(), event.currency(), TransactionType.CREDIT, eventMessage, account);
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> eventMessage) {
        BankAccount account = getAccountForProjection(event.accountId());
        account.setBalance(account.getBalance() - event.amount());
        accountRepository.save(account);
        publishOperation(event.accountId(), event.amount(), event.currency(), TransactionType.DEBIT, eventMessage, account);
    }

    @EventHandler
    public void on(AccountStatusChangedEvent event) {
        BankAccount account = getAccountForProjection(event.accountId());
        account.setStatus(event.newStatus());
        accountRepository.save(account);
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public BankAccountsResponse handle(GetAllAccounts query) {
        return new BankAccountsResponse(accountRepository.findAll()
                .stream()
                .map(BankAccountView::from)
                .toList());
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public BankAccountView handle(GetAccountById query) {
        return BankAccountView.from(accountRepository.findById(query.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + query.accountId())));
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public AccountStatementResponse handle(GetAccountStatement query) {
        return new AccountStatementResponse(findStatement(query.accountId()));
    }

    @QueryHandler
    @Transactional(readOnly = true)
    public AccountStatementResponse handle(WatchAccountOperationsQuery query) {
        // Initial subscription result: existing operations. New operations arrive through QueryUpdateEmitter.
        return new AccountStatementResponse(findStatement(query.accountId()));
    }

    private List<AccountTransactionView> findStatement(String accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return transactionRepository.findAllByBankAccount_AccountIdOrderByTimestampAsc(accountId)
                .stream().map(AccountTransactionView::from).toList();
    }

    private BankAccount getAccountForProjection(String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Projection is missing account: " + accountId));
    }

    private void publishOperation(String accountId, double amount, String currency,
                                  TransactionType type, EventMessage<?> eventMessage,
                                  BankAccount account) {
        AccountTransaction transaction = AccountTransaction.builder()
                .id(eventMessage.getIdentifier())
                .timestamp(eventMessage.getTimestamp())
                .amount(amount)
                .currency(currency)
                .type(type)
                .bankAccount(account)
                .build();
        AccountTransaction saved = transactionRepository.save(transaction);
        AccountTransactionView update = AccountTransactionView.from(saved);
        queryUpdateEmitter.emit(
                WatchAccountOperationsQuery.class,
                query -> query.accountId().equals(accountId),
                update
        );
    }
}
