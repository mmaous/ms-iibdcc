package com.ebank.msebank.services;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ebank.msebank.clients.CustomerRestClient;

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

    public List<Account> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        accounts.forEach(acc -> acc.setCustomer(customerRestClient.findCustomerById(acc.getCustomerId())));
        return accounts;
    }

    public Account getAccountById(String id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + id));
        account.setCustomer(customerRestClient.findCustomerById(account.getCustomerId()));
        return account;
    }

    public Account saveNewAccount(double initialBalance, String currency, AccountType type, String customerId) {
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

    public AccountTransaction creditAccount(String accountId, double amount) {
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

    public AccountTransaction debitAccount(String accountId, double amount) {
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

    public List<AccountTransaction> getTransactionsByAccount(String accountId) {
        getAccountById(accountId);
        return transactionRepository.findByAccountId(accountId);
    }
}
