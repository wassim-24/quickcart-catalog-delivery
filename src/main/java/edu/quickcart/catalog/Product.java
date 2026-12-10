package edu.quickcart.catalog;

import java.math.BigDecimal;

public record Product(String code, String name, BigDecimal price, boolean available) {
}
