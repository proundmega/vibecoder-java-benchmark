package com.vibecode;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class ClassGeneratorTest {

    private static final Path TMP_DIR;

    static {
        try {
            TMP_DIR = Files.createTempDirectory("generation-");
        } catch (Exception e) {
            throw new RuntimeException("Failed to create temp dir", e);
        }
    }

    @AfterEach
    void cleanup() {
        ClassGenerator.cleanup(TMP_DIR.toString());
        try {
            List<Path> dirs = Files.walk(TMP_DIR)
                .filter(Files::isDirectory)
                .sorted(Comparator.reverseOrder())
                .toList();
            for (Path p : dirs) {
                try { Files.delete(p); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    @Test
    @DisplayName("GenerateCreatesClasses")
    void generateCreatesClasses() {
        ClassGenerator.generate(40, 80, TMP_DIR.toString());
        
        assertTrue(exists(TMP_DIR.resolve("ClassNUMBER_THEORY_1.java")));
        assertTrue(exists(TMP_DIR.resolve("ClassSTRING_PROCESSING_1.java")));
        assertTrue(exists(TMP_DIR.resolve("ClassDATA_STRUCTURE_1.java")));
        assertTrue(exists(TMP_DIR.resolve("ClassSORTING_1.java")));
    }

    @Test
    @DisplayName("GenerateSingleClass")
    void generateSingleClass() throws Exception {
        cleanupForTest();
        ClassGenerator.generate(1, 100, TMP_DIR.toString());
        
        long count = Files.walk(TMP_DIR)
            .filter(Files::isRegularFile)
            .filter(p -> p.toString().endsWith(".java"))
            .count();
        assertEquals(1, count, "Should have exactly 1 class file");
    }
    
    private void cleanupForTest() throws Exception {
        Path testDir = TMP_DIR.resolve("test");
        if (Files.exists(testDir)) Files.delete(testDir);
        Files.createDirectories(testDir);
    }
    
    private boolean exists(Path path) {
        try {
            return Files.exists(path);
        } catch (Exception e) {
            return false;
        }
    }
}
