package ma.enset.billingservice.web;

import lombok.RequiredArgsConstructor;
import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.service.BillingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class BillRestController {

    private final BillingService billingService;

    @GetMapping("/fullBill/{id}")
    public Bill getFullBill(@PathVariable Long id) {
        return billingService.getFullBill(id);
    }
}
