package com.ebank.msebank;

import com.ebank.msebank.enums.AccountType;
import com.ebank.msebank.services.EbankService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class MsEbankApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsEbankApplication.class, args);
    }

    @Bean
    CommandLineRunner start(EbankService ebankService) {
        return args -> {
            var acc1 = ebankService.saveNewAccount(15000, "MAD", AccountType.CURRENT_ACCOUNT, "C01");
            var acc2 = ebankService.saveNewAccount(42000, "MAD", AccountType.SAVING_ACCOUNT, "C01");
            var acc3 = ebankService.saveNewAccount(8500, "EUR", AccountType.CURRENT_ACCOUNT, "C02");

            ebankService.creditAccount(acc1.getId(), 2500);
            ebankService.debitAccount(acc1.getId(), 1000);
            ebankService.creditAccount(acc3.getId(), 500);
        };
    }
}
