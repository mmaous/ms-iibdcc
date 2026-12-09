package com.iibdcc.ebankqueryservice.repository;

import com.iibdcc.ebankqueryservice.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<AccountTransaction, String> {
    List<AccountTransaction> findAllByBankAccount_AccountIdOrderByTimestampAsc(String accountId);
}
