package com.example.shopflow;

import java.io.File;
import java.util.Arrays;

public final class TestSupport {

    private TestSupport() {
    }

    public static boolean commandAvailable(String command) {
        String path = System.getenv("PATH");
        if (path == null) {
            return false;
        }
        return Arrays.stream(path.split(File.pathSeparator))
                .anyMatch(dir -> new File(dir, command).canExecute());
    }
}
