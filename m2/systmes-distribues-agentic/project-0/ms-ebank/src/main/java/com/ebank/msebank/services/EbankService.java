package com.ebank.msebank.services;

import com.ebank.msebank.clients.CustomerRestClient;
import com.ebank.msebank.entities.Account;
import com.ebank.msebank.entities.AccountTransaction;
import com.ebank.msebank.enums.AccountStatus;
import com.ebank.msebank.enums.AccountType;
import com.ebank.msebank.enums.TransactionType;
import com.ebank.msebank.exceptions.AccountNotFoundException;
import com.ebank.msebank.exceptions.BalanceNotSufficientException;
import com.ebank.msebank.exceptions.NegativeAmountException;
import com.ebank.msebank.repositories.AccountRepository;
import com.ebank.msebank.repositories.AccountTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class EbankService {
    private final AccountRepository accountRepository;
    private final AccountTransactionRepository transactionRepository;
    private final CustomerRestClient customerRestClient;

    @McpTool(description = "Get all bank accounts along with their associated customer details")
    public List<Account> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        accounts.forEach(acc -> acc.setCustomer(customerRestClient.findCustomerById(acc.getCustomerId())));
        return accounts;
    }

    @McpTool(description = "Get a specific bank account and its customer details by account ID")
    public Account getAccountById(
            @McpArg(description = "The unique ID of the bank account") String id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + id));
        account.setCustomer(customerRestClient.findCustomerById(account.getCustomerId()));
        return account;
    }

    @McpTool(description = "Create a new bank account for an existing customer")
    public Account saveNewAccount(
            @McpArg(description = "Initial deposit balance (must be >= 0)") double initialBalance,
            @McpArg(description = "Currency code such as MAD, EUR, or USD") String currency,
            @McpArg(description = "Account type: CURRENT_ACCOUNT or SAVING_ACCOUNT") AccountType type,
            @McpArg(description = "The customer ID (e.g., C01, C02)") String customerId) {
        if (initialBalance < 0) throw new NegativeAmountException("Initial balance cannot be negative");
        Account account = Account.builder()
                .id(UUID.randomUUID().toString())
                .balance(initialBalance)
                .createdAt(LocalDate.now())
                .currency(currency)
                .type(type)
                .status(AccountStatus.ACTIVATED)
                .customerId(customerId)
                .build();
        return accountRepository.save(account);
    }

    @McpTool(description = "Credit (deposit) a positive amount into a bank account")
    public AccountTransaction creditAccount(
            @McpArg(description = "The unique ID of the bank account to credit") String accountId,
            @McpArg(description = "The positive amount to deposit") double amount) {
        if (amount <= 0) throw new NegativeAmountException("Credit amount must be positive");
        Account account = getAccountById(accountId);
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);

        return transactionRepository.save(AccountTransaction.builder()
                .timestamp(LocalDateTime.now())
                .amount(amount)
                .type(TransactionType.CREDIT)
                .account(account)
                .build());
    }

    @McpTool(description = "Debit (withdraw) a positive amount from a bank account")
    public AccountTransaction debitAccount(
            @McpArg(description = "The unique ID of the bank account to debit") String accountId,
            @McpArg(description = "The positive amount to withdraw") double amount) {
        if (amount <= 0) throw new NegativeAmountException("Debit amount must be positive");
        Account account = getAccountById(accountId);
        if (account.getBalance() < amount) {
            throw new BalanceNotSufficientException("Insufficient balance on account: " + accountId);
        }
        account.setBalance(account.getBalance() - amount);
        accountRepository.save(account);

        return transactionRepository.save(AccountTransaction.builder()
                .timestamp(LocalDateTime.now())
                .amount(amount)
                .type(TransactionType.DEBIT)
                .account(account)
                .build());
    }

    @McpTool(description = "Get the transaction history (credits and debits) for a specific bank account")
    public List<AccountTransaction> getTransactionsByAccount(
            @McpArg(description = "The unique ID of the bank account") String accountId) {
        getAccountById(accountId);
        return transactionRepository.findByAccountId(accountId);
    }
}
