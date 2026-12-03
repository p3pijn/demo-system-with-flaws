package com.shopflow.reporting;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvWriterTest {

    @Test
    void parseLineKeepsQuotedDelimiters() {
        assertThat(CsvWriter.parseLine("a,\"b,c\",d", ',')).containsExactly("a", "b,c", "d");
    }

    @Test
    void writeEmitsHeaderThenOneLinePerRow() {
        List<Object[]> rows = Collections.singletonList(new Object[] {"INV-1", 42L, "12.00"});

        assertThat(CsvWriter.write("invoice,order,amount", rows))
                .isEqualTo("invoice,order,amount\nINV-1,42,12.00\n");
    }

    @Test
    void writeQuotesCellsWithCommasAndDoublesQuotes() {
        List<Object[]> rows = Collections.singletonList(new Object[] {"a,b", "say \"hi\""});

        assertThat(CsvWriter.write("x,y", rows)).isEqualTo("x,y\n\"a,b\",\"say \"\"hi\"\"\"\n");
    }

    @Test
    void writeRendersNullAsEmptyCell() {
        List<Object[]> rows = Collections.singletonList(new Object[] {null, "end"});

        assertThat(CsvWriter.write("x,y", rows)).isEqualTo("x,y\n,end\n");
    }
}
