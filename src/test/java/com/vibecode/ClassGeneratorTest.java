package com.vibecode;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.Comparator;

public class ClassGeneratorTest {

    static final Path BASE_DIR = Path.of("target", "generation", "test");
    private static int testCounter = 0;

    private static Path uniqueDir(String prefix) throws Exception {
        testCounter++;
        Files.createDirectories(BASE_DIR);
        String id = String.valueOf(testCounter);
        Path dir = BASE_DIR.resolve(prefix + "_" + id);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
        return dir;
    }

    private static void cleanup(Path dir) throws Exception {
        if (Files.exists(dir)) {
            Files.walk(dir)
                .sorted(Comparator.reverseOrder())
                .forEach(p -> {
                    try { Files.delete(p); } catch (Exception ignored) {}
                });
        }
    }

    @Test
    @DisplayName("GenerateCreatesClasses")
    void generateCreatesClasses() throws Exception {
        Path outputDir = BASE_DIR.resolve("creates-test")
                                         .normalize()
                                         .toAbsolutePath();
        Files.deleteIfExists(outputDir);
        Files.createDirectories(outputDir);
        
        try {
            ClassGenerator.generate(40, 80, outputDir.toString());
            
            String[] requiredTags = {"NUMBER_THEORY", "STRING_PROCESSING", "DATA_STRUCTURE", "SORTING"};
            boolean allFound = true;
            
            for (String tag : requiredTags) {
                boolean tagFound = Files.exists(outputDir.resolve("Class" + tag + "_1.java")) ||
                                  Files.exists(outputDir.resolve("Class" + tag + "_2.java")) ||
                                  Files.exists(outputDir.resolve("Class" + tag + "_3.java")) ||
                                  Files.exists(outputDir.resolve("Class" + tag + "_4.java"));
                
                if (!tagFound) {
                    allFound = false;
                }
            }
            
            assertTrue(allFound, "Should generate classes from all tag types");
        } finally {
            cleanup(outputDir);
        }
    }

    @Test
    @DisplayName("GenerateSingleClass")
    void generateSingleClass() throws Exception {
        Path outputDir = uniqueDir("single-");
        
        ClassGenerator.generate(1, 100, outputDir.toString());
        
        long count = Files.walk(outputDir)
            .filter(Files::isRegularFile)
            .filter(p -> p.toString().endsWith(".java") && !p.toString().endsWith("Test.java"))
            .count();
        assertEquals(1, count, "Should have exactly 1 class file");
        
        Path javaFile = Files.find(outputDir, 1, (path, attr) -> path.toString().endsWith(".java"))
            .findFirst()
            .orElseThrow(() -> new AssertionError("No Java file found"));
        assertTrue(Files.size(javaFile) > 500, "File should have substantial content");
        
        cleanup(outputDir);
    }

    @Test
    @DisplayName("ClassHasConstantsAndMethods")
    void classHasConstantsAndMethods() throws Exception {
        Path outputDir = uniqueDir("has-");
        
        ClassGenerator.generate(1, 80, outputDir.toString());
        
        long javaCount = Files.walk(outputDir)
            .filter(Files::isRegularFile)
            .filter(p -> p.toString().endsWith(".java"))
            .count();
        assertTrue(javaCount >= 1, "Should generate at least one Java file");
        
        Path javaFile = Files.find(outputDir, 1, (path, attr) -> path.toString().endsWith(".java"))
            .findFirst()
            .orElseThrow(() -> new AssertionError("No Java file found"));
        
        String content = Files.readString(javaFile);
        assertTrue(content.contains("package com.vibecode"));
        assertTrue(content.contains("public class"));
        assertTrue(content.contains("public static"));
        assertTrue(content.contains("final long"));
        
        cleanup(outputDir);
    }
}
