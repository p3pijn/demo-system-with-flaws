package com.example.shopflow.reporting;

import java.util.ArrayList;
import java.util.List;

public final class CsvWriter {

    private CsvWriter() {
    }

    public static List<String> parseLine(String line, char delimiter) {
        List<String> cells = new ArrayList<>();
        if (line == null) {
            return cells;
        }
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        boolean escaped = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (escaped) {
                current.append(c);
                escaped = false;
            } else if (c == '\\' && quoted) {
                escaped = true;
            } else if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == delimiter && !quoted) {
                cells.add(current.toString().trim());
                current.setLength(0);
            } else if (c == '\r' || c == '\n') {
                continue;
            } else {
                current.append(c);
            }
        }
        if (current.length() > 0 || !cells.isEmpty()) {
            cells.add(current.toString().trim());
        }
        return cells;
    }
}
