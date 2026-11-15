package com.ebank.customer;

import com.ebank.customer.entities.Customer;
import com.ebank.customer.repositories.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MsCustomerApplication {
    public static void main(String[] args) {
        SpringApplication.run(MsCustomerApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CustomerRepository customerRepository) {
        return args -> {
            customerRepository.save(Customer.builder().id("C01").name("Yassine Mansouri").email("yassine@ebank.ma").build());
            customerRepository.save(Customer.builder().id("C02").name("Salma Berrada").email("salma@ebank.ma").build());
        };
    }
}
