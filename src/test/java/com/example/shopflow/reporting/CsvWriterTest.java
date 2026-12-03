package com.example.shopflow.reporting;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CsvWriterTest {

    @Test
    void parseLineKeepsQuotedDelimiters() {
        assertThat(CsvWriter.parseLine("a,\"b,c\",d", ',')).containsExactly("a", "b,c", "d");
    }
}
