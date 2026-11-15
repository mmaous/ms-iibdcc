package com.ebank.msebank.repositories;

import com.ebank.msebank.entities.AccountTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long> {
    List<AccountTransaction> findByAccountId(String accountId);
}
