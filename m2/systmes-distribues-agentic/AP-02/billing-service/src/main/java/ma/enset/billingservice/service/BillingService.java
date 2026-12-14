package ma.enset.billingservice.service;

import lombok.RequiredArgsConstructor;
import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.feign.CustomerRestClient;
import ma.enset.billingservice.feign.ProductRestClient;
import ma.enset.billingservice.repositories.BillRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BillingService {

    private final BillRepository billRepository;
    private final CustomerRestClient customerRestClient;
    private final ProductRestClient productRestClient;

    public Bill getFullBill(Long id) {
        Bill bill = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + id));
        bill.setCustomer(customerRestClient.getCustomerById(bill.getCustomerId()));
        bill.getProductItems().forEach(item ->
                item.setProduct(productRestClient.getProductById(item.getProductId()))
        );
        return bill;
    }

    public List<Bill> getBillsByCustomerId(Long customerId) {
        List<Bill> bills = billRepository.findByCustomerId(customerId);
        bills.forEach(bill -> {
            bill.setCustomer(customerRestClient.getCustomerById(bill.getCustomerId()));
            bill.getProductItems().forEach(item ->
                    item.setProduct(productRestClient.getProductById(item.getProductId()))
            );
        });
        return bills;
    }
}
