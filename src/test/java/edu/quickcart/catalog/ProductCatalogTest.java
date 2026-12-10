package edu.quickcart.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ProductCatalogTest {

    private final ProductCatalog catalog = new ProductCatalog();

    @Test
    void shouldFindAProductIgnoringCodeCase() {
        assertThat(catalog.findByCode("sku-77"))
                .isPresent()
                .get()
                .extracting(Product::name)
                .isEqualTo("Noise-cancelling headphones");
    }
}
