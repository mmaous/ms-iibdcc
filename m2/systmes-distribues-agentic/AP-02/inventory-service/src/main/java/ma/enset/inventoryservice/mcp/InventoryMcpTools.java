package ma.enset.inventoryservice.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.inventoryservice.entities.Product;
import ma.enset.inventoryservice.repositories.ProductRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InventoryMcpTools {

    private final ProductRepository productRepository;

    @McpTool(description = "Retrieve all products in inventory along with their prices and stock quantities")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @McpTool(description = "Retrieve a specific product by its numeric ID")
    public Product getProductById(
            @McpToolParam(description = "The unique numeric ID of the product") Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
    }
}
