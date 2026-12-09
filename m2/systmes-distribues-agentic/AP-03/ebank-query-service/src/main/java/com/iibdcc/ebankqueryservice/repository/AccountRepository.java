package com.iibdcc.ebankqueryservice.repository;

import com.iibdcc.ebankqueryservice.entities.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<BankAccount, String> { }
