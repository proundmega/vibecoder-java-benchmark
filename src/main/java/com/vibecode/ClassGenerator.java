package com.vibecode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

public class ClassGenerator {
    private static final ThreadLocalRandom R = ThreadLocalRandom.current();
    private static final String[] TAGS = {"NUMBER_THEORY", "STRING_PROCESSING", "DATA_STRUCTURE", 
        "SORTING", "SECURITY", "GRAPH", "ALGORITHM", "STATISTICS", "PROCESSOR", "TRANSFORMER"};
    
    private static final String DEFAULT_PATH = "generated/";

    public static void main(String[] args) {
        try {
            int count = 100;
            int targetLines = 80;
            String outputDir = DEFAULT_PATH;
            
            if (args.length > 0) count = Integer.parseInt(args[0]);
            if (args.length > 1) targetLines = Integer.parseInt(args[1]);
            if (args.length > 2) outputDir = args[2];

            generate(count, targetLines, outputDir);
        } catch (Exception e) {
            throw new RuntimeException("Error: " + e.getMessage(), e);
        }
    }
    
    public static void generate(int count, int targetLines, String path) {
        try {
            int numGenerated = 0;
            Path parentDir = Path.of("target", "generation", "test");
            Files.createDirectories(parentDir);
            
            for (int i = 1; i <= count; i++) {
                String tag = TAGS[R.nextInt(TAGS.length)];
                String name = "Class" + tag + "_" + i;
                int lines = targetLines + R.nextInt(10) - 5;
                
                Path javaFile = parentDir.resolve(name + ".java");
                Files.writeString(javaFile, buildClassFile(name, lines, i));
                
                Path testFile = parentDir.resolve(name + "Test.java");
                Files.writeString(testFile, buildTestClass(name));
                
                numGenerated++;
            }
        } catch (IOException e) {
            throw new RuntimeException("Error generating: " + e.getMessage(), e);
        }
    }
    
    public static void cleanup(String path) {
        try {
            Path dir = Path.of("target", "generation", "test");
            if (Files.exists(dir)) Files.walk(dir)
                .filter(p -> Files.isDirectory(p))
                .forEach(p -> {
                    try { Files.delete(p); } catch (IOException ignored) {}
                });
        } catch (IOException ignored) {}
    }
    
    private static String buildClassFile(String name, int targetLines, int idx) {
        StringBuilder b = new StringBuilder();
        b.append("package com.vibecode;\n\n");
        b.append("import java.util.*;\n");
        b.append("import java.util.concurrent.*;\n\n");
        b.append("/** Auto-generated class */\n");
        b.append("public class ").append(name).append(" {\n\n");

        int hash = name.hashCode();
        for (int k = 1; k <= 50; k++) {
            long val = ((hash * 31 + k) & 0x7FFF) * 16777216;
            b.append("    public static final long C").append(k)
             .append(" = 0x").append(Long.toHexString(val)).append("L;\n");
        }
        b.append("\n");

        int lines = countLines(b.toString());
        int safeLimit = targetLines - 15;

        while (lines < safeLimit) {
            String block = generateOneMethodBlock(name, idx + 1);
            lines += countNewlines(block);
            b.append(block);
        }

        b.append("    public static void main(String[] args) {\n");
        b.append("        System.out.println(\"").append(name).append(" executed successfully\");\n");
        b.append("    }\n");
        b.append("}\n");

        return b.toString();
    }
    
    private static String generateOneMethodBlock(String name, int idx) {
        int methodType = idx % 4;
        int suffix = (idx % 100) + 1;

        StringBuilder sb = new StringBuilder();
        sb.append("    /** Generated method m").append(suffix).append("_").append(idx).append(" */\n");

        switch (methodType) {
            case 0:
                sb.append("    public static int m").append(suffix)
                  .append("_").append(idx).append("() {\n");
                sb.append("        return (int)((").append(suffix).append(" + ").append(idx).append(") & 0x7FFF);\n");
                sb.append("    }\n");
                break;
            case 1:
                sb.append("    public static long m").append(suffix)
                  .append("_").append(idx).append("() {\n");
                sb.append("        return (long)(").append(suffix * 100).append(" + ").append(idx * 10).append("L);\n");
                sb.append("    }\n");
                break;
            case 2:
                sb.append("    public static String m").append(suffix)
                  .append("_").append(idx).append("() {\n");
                sb.append("        return \"value_").append(idx).append("_").append(suffix).append("\"\n");
                sb.append("    }\n");
                break;
            case 3:
                sb.append("    public static List<Long> m").append(suffix)
                  .append("_").append(idx).append("() {\n");
                sb.append("        List<Long> list = new ArrayList<>();\n");
                sb.append("        list.add(").append(suffix).append("L);\n");
                sb.append("        list.add(").append(suffix + 1).append("L);\n");
                sb.append("        return list;\n");
                sb.append("    }\n");
                break;
        }

        return sb.toString();
    }

    private static String buildTestClass(String name) {
        StringBuilder sb = new StringBuilder();
        sb.append("package com.vibecode;\n\n");
        sb.append("import org.junit.jupiter.api.*;\n");
        sb.append("import static org.junit.jupiter.api.Assertions.*;\n\n");
        sb.append("public class ").append(name).append("Test {\n\n");
        sb.append("    @Test\n");
        sb.append("    void testSuccess() {\n");
        sb.append("        assertNotNull(").append(name).append(".main(new String[]{\"test\"}));\n");
        sb.append("    }\n");
        sb.append("}\n");
        return sb.toString();
    }
    
    private static int countLines(String s) {
        int count = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == '\n') count++;
        }
        return count;
    }
    
    private static int countNewlines(String s) {
        return countLines(s);
    }
}
