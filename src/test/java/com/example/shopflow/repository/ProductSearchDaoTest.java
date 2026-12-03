package com.example.shopflow.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.domain.Product;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductSearchDaoTest {

    @Autowired
    private ProductSearchDao productSearchDao;

    @Test
    void searchFindsProductByName() {
        List<Product> found = productSearchDao.search("Widget");
        assertThat(found).isNotEmpty();
        assertThat(found.get(0).getName()).isEqualTo("Widget");
    }
}
