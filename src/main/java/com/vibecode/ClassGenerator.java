package com.vibecode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.concurrent.ThreadLocalRandom;

public class ClassGenerator {

    private static final ThreadLocalRandom R = ThreadLocalRandom.current();
    private static final Path SRC = Paths.get("src/main/java/com/vibecode");
    private static final Path TEST = Paths.get("src/test/java/com/vibecode");

    private static final String[] TAGS = {"NUMBER_THEORY", "STRING_PROCESSING", "DATA_STRUCTURE",
                                          "SORTING", "SECURITY", "GRAPH", "ALGORITHM",
                                          "STATISTICS", "PROCESSOR", "TRANSFORMER"};

    public static void main(String[] args) {
        try {
            int n = (args.length > 0) ? Integer.parseInt(args[0]) : 5000;
            int target = (args.length > 1) ? Math.min(1000, Math.max(500, Integer.parseInt(args[1]))) : 750;
            generate(n, target);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private static void generate(int n, int target) {
        System.out.println("=== GENERATING " + n + " CLASSES ===");
        HashSet<String> generated = new HashSet<>();

        for (int i = 1; i <= n && i <= 5000; i++) {
            String tag = TAGS[R.nextInt(TAGS.length)];
            String name = "Class" + tag + "_" + i;
            
            if (generated.contains(name)) {
                System.out.println("## Skipping duplicate: " + name);
                continue;
            }
            generated.add(name);

            try {
                String java = template(name, i);
                writeFile(SRC.resolve(name + ".java"), java);

                String test = testTemplate(name);
                writeFile(TEST.resolve(name + "Test.java"), test);

                System.out.println("## Generated: " + name);
            } catch (IOException e) {
                System.err.println("Fail: " + name);
            }
        }

        System.out.println("=== DONE ===");
    }

    private static String template(String name, int targetLines) {
        StringBuilder b = new StringBuilder();
        
        b.append("package com.vibecode;\n");
        b.append("import java.util.*;\nimport java.util.concurrent.*;\n");
        b.append("public class ").append(name).append(" {\n\n");
        b.append("    private static final long SEED = 123456789L;\n\n");

        for (int k = 1; k <= 50; k++) {
            b.append("    private static final int C").append(k).append(" = ").append(k * 10).append(";\n");
        }

        int lines = b.length();
        StringBuilder m = new StringBuilder();

        String[] prefixes = {"computeOp", "processData", "analyzeInput", "transformValue", "validateConfig",
                            "buildResult", "generateOutput", "loadSettings", "saveState", "initEngine",
                            "executeLogic", "filterRecords", "aggregateMetrics", "normalizeData", "encryptBytes",
                            "decryptBytes", "hashInput", "signMessage", "verifySignature", "compressFile",
                            "decompressData", "splitString", "mergeObjects", "mapValues", "reduceItems"};

        int idx = 0;
        while (lines < targetLines) {
            lines += 40;
            int num = idx % 26;
            String op = prefixes[(idx / 26) % prefixes.length];
            String charOp = String.valueOf((char)('a' + num % 26));
            m.append("    // Method ").append(op).append(num).append(charOp).append("\n");
            m.append("    public static int ").append(op).append(num).append(charOp).append("() {\n");
            m.append("        throw new RuntimeException(\"not implemented\");\n    }\n\n");
            idx++;
        }

        b.append(m);
        b.append("    public static void main(String[] args) {} }\n");

        return b.toString();
    }

    private static String testTemplate(String name) {
        StringBuilder b = new StringBuilder();
        b.append("package com.vibecode;\nimport org.junit.jupiter.api.*;\nimport static org.junit.jupiter.api.Assertions.*;\n");
        b.append("public class ").append(name).append("Test {\n");
        b.append("    @Test public void testInit() { assertNotNull(new ").append(name).append("()); }\n");
        b.append("}\n");
        return b.toString();
    }

    private static void writeFile(Path p, String content) throws IOException {
        Files.createDirectories(p.getParent());
        Files.write(p, content.getBytes(StandardCharsets.UTF_8));
    }
}
