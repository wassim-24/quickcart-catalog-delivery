package edu.quickcart.catalog;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ProductController {

    private final ProductCatalog catalog;
    private final String banner;
    private final String version;

    public ProductController(
            ProductCatalog catalog,
            @Value("${catalog.banner}") String banner,
            @Value("${info.app.version}") String version) {
        this.catalog = catalog;
        this.banner = banner;
        this.version = version;
    }

    @GetMapping("/products")
    public List<Product> findAll() {
        return catalog.findAll();
    }

    @GetMapping("/products/{code}")
    public Product findOne(@PathVariable String code) {
        return catalog.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Unknown product: " + code));
    }

    @GetMapping("/about")
    public Map<String, String> about() {
        return Map.of(
                "service", "quickcart-catalog",
                "banner", banner,
                "version", version);
    }
}
