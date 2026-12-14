package ma.enset.billingservice.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.billingservice.entities.Bill;
import ma.enset.billingservice.service.BillingService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BillingMcpTools {

    private final BillingService billingService;

    @McpTool(description = "Retrieve a complete invoice (bill) by its ID, including customer details, product line items, and total amount")
    public Bill getFullBill(
            @McpToolParam(description = "The unique numeric ID of the bill/invoice") Long billId) {
        return billingService.getFullBill(billId);
    }

    @McpTool(description = "Retrieve all invoices belonging to a specific customer ID")
    public List<Bill> getCustomerBills(
            @McpToolParam(description = "The unique numeric ID of the customer") Long customerId) {
        return billingService.getBillsByCustomerId(customerId);
    }
}
