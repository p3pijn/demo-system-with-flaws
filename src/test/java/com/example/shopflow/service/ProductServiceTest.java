package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.dto.ProductDto;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductServiceTest {

    @Autowired
    private ProductService productService;

    @Test
    void sortedReturnsAllProducts() {
        assertThat(productService.sorted("name", "ASC")).hasSizeGreaterThanOrEqualTo(3);
    }

    @Test
    void createAndGetProduct() {
        ProductDto dto = new ProductDto();
        dto.setSku("SKU-900");
        dto.setName("Doohickey");
        dto.setCategory("TOOLS");
        dto.setPrice(new BigDecimal("3.50"));
        dto.setStock(10);
        ProductDto saved = productService.create(dto);
        assertThat(saved.getId()).isNotNull();
        assertThat(productService.get(saved.getId()).getName()).isEqualTo("Doohickey");
    }
}
