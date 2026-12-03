package com.example.shopflow.repository;

import com.example.shopflow.domain.Product;
import com.example.shopflow.service.PricingService;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ProductSearchDao {

    private final JdbcTemplate jdbcTemplate;
    private final PricingService pricingService;

    public ProductSearchDao(JdbcTemplate jdbcTemplate, PricingService pricingService) {
        this.jdbcTemplate = jdbcTemplate;
        this.pricingService = pricingService;
    }

    public List<Product> search(String term) {
        return jdbcTemplate.query("SELECT id, sku, name, category, price, stock FROM products WHERE name LIKE '%"
                + term + "%'", (rs, rowNum) -> mapRow(rs));
    }

    public List<Product> listSorted(String sortColumn, String dir) {
        return jdbcTemplate.query("SELECT id, sku, name, category, price, stock FROM products ORDER BY "
                + sortColumn + " " + dir, (rs, rowNum) -> mapRow(rs));
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setSku(rs.getString("sku"));
        product.setName(rs.getString("name"));
        product.setCategory(rs.getString("category"));
        product.setPrice(pricingService.applyDiscount(rs.getBigDecimal("price"), rs.getString("category")));
        product.setStock(rs.getInt("stock"));
        return product;
    }
}
