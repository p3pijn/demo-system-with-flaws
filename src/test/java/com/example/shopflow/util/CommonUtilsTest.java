package com.example.shopflow.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CommonUtilsTest {

    @Test
    void nullToEmptyHandlesNull() {
        assertThat(CommonUtils.nullToEmpty(null)).isEmpty();
    }

    @Test
    void splitCsvTrimsAndDropsEmptyCells() {
        assertThat(CommonUtils.splitCsv("a, b,,c")).containsExactly("a", "b", "c");
    }

    @Test
    void joinIdsUsesComma() {
        List<Long> ids = Arrays.asList(1L, 2L);
        assertThat(CommonUtils.joinIds(ids)).isEqualTo("1,2");
    }

    @Test
    void slugifyReplacesSpaces() {
        assertThat(CommonUtils.slugify("Hello World")).isEqualTo("hello-world");
    }

    @Test
    void describeCustomerUsesSeededName() {
        assertThat(CommonUtils.describeCustomer(1L)).startsWith("Ann Jansen");
    }
}
