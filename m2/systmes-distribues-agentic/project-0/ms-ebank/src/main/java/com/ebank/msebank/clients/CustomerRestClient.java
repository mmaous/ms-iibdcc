package com.ebank.msebank.clients;

import com.ebank.msebank.models.Customer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "MS-CUSTOMER")
public interface CustomerRestClient {

    @GetMapping("/api/customers/{id}")
    @CircuitBreaker(name = "customerService", fallbackMethod = "getDefaultCustomer")
    Customer findCustomerById(@PathVariable String id);

    default Customer getDefaultCustomer(String id, Exception exception) {
        return Customer.builder()
                .id(id)
                .name("Unavailable Customer")
                .email("unavailable@ebank.ma")
                .build();
    }
}
