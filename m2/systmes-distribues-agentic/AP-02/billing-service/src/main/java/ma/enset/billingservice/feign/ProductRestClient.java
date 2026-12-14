package ma.enset.billingservice.feign;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import ma.enset.billingservice.model.Product;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "INVENTORY-SERVICE")
public interface ProductRestClient {

    @GetMapping("/products/{id}")
    @CircuitBreaker(name = "inventoryService", fallbackMethod = "getDefaultProduct")
    Product getProductById(@PathVariable("id") Long id);

    @GetMapping("/products")
    PagedModel<Product> getAllProducts();

    default Product getDefaultProduct(Long id, Exception exception) {
        return Product.builder()
                .id(id)
                .name("Default Product (Service Unavailable)")
                .price(0.0)
                .quantity(0)
                .build();
    }
}
