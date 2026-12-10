package edu.quickcart.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ProductCatalog {

    private final List<Product> products = List.of(
            new Product("SKU-77", "Noise-cancelling headphones", new BigDecimal("149.90"), true),
            new Product("SKU-42", "Mechanical keyboard", new BigDecimal("89.50"), true),
            new Product("SKU-13", "USB-C docking station", new BigDecimal("119.00"), false)
    );

    public List<Product> findAll() {
        return products;
    }

    public Optional<Product> findByCode(String code) {
        return products.stream()
                .filter(product -> product.code().equalsIgnoreCase(code))
                .findFirst();
    }
}
