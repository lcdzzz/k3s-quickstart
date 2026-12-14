package com.k3sshop.product.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final JdbcTemplate jdbcTemplate;

    public ProductController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public record ProductItem(Long id, String name, BigDecimal price, Integer stock, String description) {}

    @GetMapping
    public Map<String, Object> listProducts() {
        List<ProductItem> items = jdbcTemplate.query(
                "SELECT id, name, price, stock, description FROM product ORDER BY id ASC",
                (rs, rowNum) -> new ProductItem(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getBigDecimal("price"),
                        rs.getInt("stock"),
                        rs.getString("description")
                )
        );
        return Map.of(
                "code", 200,
                "data", items
        );
    }
}
