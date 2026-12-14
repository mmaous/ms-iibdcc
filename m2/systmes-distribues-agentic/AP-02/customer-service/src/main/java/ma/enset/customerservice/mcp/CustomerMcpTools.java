package ma.enset.customerservice.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.customerservice.entities.Customer;
import ma.enset.customerservice.repositories.CustomerRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CustomerMcpTools {

    private final CustomerRepository customerRepository;

    @McpTool(description = "Retrieve the complete list of all registered customers")
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @McpTool(description = "Find a specific customer by their numeric ID")
    public Customer getCustomerById(
            @McpToolParam(description = "The unique numeric ID of the customer") Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with ID: " + id));
    }

    @McpTool(description = "Create and register a new customer with a name and email")
    public Customer createCustomer(
            @McpToolParam(description = "Full name of the customer") String name,
            @McpToolParam(description = "Email address of the customer") String email) {
        return customerRepository.save(Customer.builder().name(name).email(email).build());
    }
}