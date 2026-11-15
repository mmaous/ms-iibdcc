package com.ebank.msebank.web;

import com.ebank.msebank.entities.Account;
import com.ebank.msebank.entities.AccountTransaction;
import com.ebank.msebank.enums.AccountType;
import com.ebank.msebank.services.EbankService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountRestController {
    private final EbankService ebankService;

    @GetMapping
    public List<Account> allAccounts() {
        return ebankService.getAllAccounts();
    }

    @GetMapping("/{id}")
    public Account accountById(@PathVariable String id) {
        return ebankService.getAccountById(id);
    }

    @PostMapping
    public Account createAccount(@RequestParam double initialBalance,
                                 @RequestParam(defaultValue = "MAD") String currency,
                                 @RequestParam AccountType type,
                                 @RequestParam String customerId) {
        return ebankService.saveNewAccount(initialBalance, currency, type, customerId);
    }

    @PostMapping("/{id}/credit")
    public AccountTransaction credit(@PathVariable String id, @RequestParam double amount) {
        return ebankService.creditAccount(id, amount);
    }

    @PostMapping("/{id}/debit")
    public AccountTransaction debit(@PathVariable String id, @RequestParam double amount) {
        return ebankService.debitAccount(id, amount);
    }

    @GetMapping("/{id}/transactions")
    public List<AccountTransaction> transactions(@PathVariable String id) {
        return ebankService.getTransactionsByAccount(id);
    }
}
