package com.vibecode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates thousands of Java benchmark classes with varying sizes
 * across multiple algorithmic domains. Output goes to the "generated/"
 * module which has its own pom.xml, keeping the generator code
 * cleanly separated from synthesized code.
 *
 * Usage:
 *   mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="5000 750"
 *   mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="10000 1000"
 */
public class ClassGenerator {

    private static final ThreadLocalRandom R = ThreadLocalRandom.current();

    /** Directory for generated source code (main) */
    private static final Path GENERATED_SRC = getPathOrDefault("generated.javaSrc", "generated/src/main/java/com/vibecode");

    /** Directory for generated test code */
    private static final Path GENERATED_TEST = getPathOrDefault("generated.javaTest", "generated/src/test/java/com/vibecode");

    /** Root directory for generated project */
    private static final Path GENERATED_ROOT = getPathOrDefault("generated.root", "generated");

    /** Maven project file template for the generated project */
    private static final String GENERATED_POM_TEMPLATE = """
            <?xml version="1.0" encoding="UTF-8"?>
            <project xmlns="http://maven.apache.org/POM/4.0.0"
                     xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                     xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                <modelVersion>4.0.0</modelVersion>

                <groupId>com.vibecode</groupId>
                <artifactId>generated</artifactId>
                <version>1.0-SNAPSHOT</version>
                <packaging>jar</packaging>

                <name>generated</name>
                <description>Auto-generated benchmark classes</description>

                <properties>
                    <maven.compiler.source>17</maven.compiler.source>
                    <maven.compiler.target>17</maven.compiler.target>
                    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
                    <junit.version>5.10.1</junit.version>
                    <mockito.version>5.8.0</mockito.version>
                </properties>

                <dependencies>
                    <dependency>
                        <groupId>org.junit.jupiter</groupId>
                        <artifactId>junit-jupiter-api</artifactId>
                        <version>${junit.version}</version>
                        <scope>test</scope>
                    </dependency>
                    <dependency>
                        <groupId>org.junit.jupiter</groupId>
                        <artifactId>junit-jupiter-engine</artifactId>
                        <version>${junit.version}</version>
                        <scope>test</scope>
                    </dependency>
                    <dependency>
                        <groupId>org.mockito</groupId>
                        <artifactId>mockito-core</artifactId>
                        <version>${mockito.version}</version>
                        <scope>test</scope>
                    </dependency>
                    <dependency>
                        <groupId>org.mockito</groupId>
                        <artifactId>mockito-junit-jupiter</artifactId>
                        <version>${mockito.version}</version>
                        <scope>test</scope>
                    </dependency>
                </dependencies>

                <build>
                    <plugins>
                        <plugin>
                            <groupId>org.apache.maven.plugins</groupId>
                            <artifactId>maven-compiler-plugin</artifactId>
                            <version>3.12.0</version>
                            <configuration>
                                <source>17</source>
                                <target>17</target>
                                <encoding>UTF-8</encoding>
                                <compilerArgs>
                                    <arg>-parameters</arg>
                                </compilerArgs>
                            </configuration>
                        </plugin>
                        <plugin>
                            <groupId>org.apache.maven.plugins</groupId>
                            <artifactId>maven-surefire-plugin</artifactId>
                            <version>3.2.3</version>
                        </plugin>
                    </plugins>
                </build>
            </project>
            """;

    private static final String[] TAGS = {
        "NUMBER_THEORY", "STRING_PROCESSING", "DATA_STRUCTURE",
        "SORTING", "SECURITY", "GRAPH", "ALGORITHM",
        "STATISTICS", "PROCESSOR", "TRANSFORMER"
    };

    /** Distinct method name prefixes for variety */
    private static final String[] METHOD_PREFIXES = {
        "compute", "process", "analyze", "transform", "validate",
        "build", "generate", "load", "save", "init",
        "execute", "filter", "aggregate", "normalize", "resolve",
        "derive", "apply", "calculate", "evaluate", "construct",
        "assemble", "dispatch", "route", "sort", "rank"
    };

    public static void main(String[] args) {
        try {
            int count = parseArg(args, 0, 5000);
            int targetLines = parseArg(args, 1, 750);
            boolean clean = parseFlag(args, 2, true);

            if (clean) {
                cleanOutput();
            }

            generate(count, targetLines);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static int parseArg(String[] args, int index, int defaultValue) {
        if (args.length > index) {
            try {
                return Integer.parseInt(args[index]);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private static boolean parseFlag(String[] args, int index, boolean defaultValue) {
        if (args.length > index) {
            return Boolean.parseBoolean(args[index]);
        }
        return defaultValue;
    }

    private static Path getPathOrDefault(String propKey, String defaultPath) {
        String value = System.getProperty(propKey);
        if (value != null && !value.isEmpty()) {
            return Paths.get(value);
        }
        return Paths.get(defaultPath);
    }

    /** Remove and recreate the entire generated project from scratch */
    private static void cleanOutput() throws IOException {
        if (Files.exists(GENERATED_ROOT)) {
            walkAndDelete(GENERATED_ROOT);
        }
        Files.createDirectories(GENERATED_SRC);
        Files.createDirectories(GENERATED_TEST);
        
        // Create the standalone Maven project file
        Files.write(GENERATED_ROOT.resolve("pom.xml"), GENERATED_POM_TEMPLATE.getBytes(StandardCharsets.UTF_8));
        
        System.out.println("--- Created fresh project: " + GENERATED_ROOT + " ---");
    }

    private static void walkAndDelete(Path root) throws IOException {
        try (var stream = Files.walk(root)) {
            stream.sorted((a, b) -> b.compareTo(a))
                  .forEach(p -> {
                      try { Files.delete(p); } catch (IOException ignored) {}
                  });
        }
    }

    /** Count newlines in a string builder */
    private static int countNewlines(StringBuilder sb) {
        int count = 0;
        for (int i = 0; i < sb.length(); i++) {
            if (sb.charAt(i) == '\n') count++;
        }
        return count;
    }

    /** Count lines in a string (approximate by counting newlines) */
    private static int countLines(StringBuilder sb) {
        return countNewlines(sb);
    }

    /** Orchestrate generation of all classes */
    private static void generate(int n, int targetLines) throws IOException {
        System.out.println("=== GENERATING " + n + " CLASSES (target ~" + targetLines + " lines) ===");
        long start = System.nanoTime();
        Set<String> seenNames = ConcurrentHashMap.newKeySet();
        AtomicInteger mainCount = new AtomicInteger(0);
        AtomicInteger dupCount = new AtomicInteger(0);

        for (int i = 1; i <= n && i <= 10000; i++) {
            String tag = TAGS[R.nextInt(TAGS.length)];
            String name = "Class" + tag + "_" + i;

            if (!seenNames.add(name)) {
                dupCount.incrementAndGet();
                continue;
            }

            int effectiveLines = targetLines + R.nextInt(20) - 10; // small variance

            String javaCode = buildClassFile(name, effectiveLines);
            Files.write(GENERATED_SRC.resolve(name + ".java"), javaCode.getBytes(StandardCharsets.UTF_8));

            String testCode = buildTestClass(name);
            Files.write(GENERATED_TEST.resolve(name + "Test.java"), testCode.getBytes(StandardCharsets.UTF_8));

            mainCount.incrementAndGet();

            if (mainCount.get() % 500 == 0) {
                long elapsed = (System.nanoTime() - start) / 1_000_000;
                long rate = (mainCount.get() * 1000L) / Math.max(1, elapsed);
                System.out.println("  [" + elapsed + "ms] " + mainCount.get() + " classes (" + rate + "/s)");
            }
        }

        long elapsed = (System.nanoTime() - start) / 1_000_000;
        System.out.println("=== DONE: " + mainCount.get() + " classes in " + elapsed + "ms (" + dupCount.get() + " duplicates skipped) ===");
    }

    /** Build the full .java source for a generated class */
    private static String buildClassFile(String name, int targetLines) {
        StringBuilder b = new StringBuilder(8192);

        b.append("package com.vibecode;\n\n");
        b.append("import java.util.*;\n");
        b.append("import java.util.concurrent.*;\n\n");
        b.append("/** Auto-generated class with ~").append(targetLines).append(" lines of code */\n");
        b.append("public class ").append(name).append(" {\n\n");

        // Constant fields (50 per class)
        for (int k = 1; k <= 50; k++) {
            b.append("    public static final long C").append(k)
             .append(" = 0x").append(Long.toHexString(k * 0xDEADBEEFL ^ System.nanoTime())).append("L;\n");
        }
        b.append("\n");

        // Estimate starting line count (header + constants)
        int lines = countLines(b);
        int safeLimit = targetLines - 15; // reserve lines for inner classes and main method

        while (lines < safeLimit) {
            String block = generateOneMethodBlock();
            lines += countNewlines(block);
            b.append(block);
        }

        // Inner classes for structural variety
        b.append("    /** Node used for tree/graph operations */\n");
        b.append("    public static class Node<V> {\n");
        b.append("        public V value;\n");
        b.append("        public Node<V> left;\n");
        b.append("        public Node<V> right;\n");
        b.append("        public Node(V v) { this.value = v; }\n");
        b.append("    }\n\n");

        b.append("    /** Aggregated result holder */\n");
        b.append("    public static class Result {\n");
        b.append("        public long sum;\n");
        b.append("        public int count;\n");
        b.append("        public double average;\n");
        b.append("        private Result(long s, int c) { sum = s; count = c; average = c > 0 ? (double)s / c : 0; }\n");
        b.append("        public static Result of(long s, int c) { return new Result(s, c); }\n");
        b.append("    }\n\n");

        b.append("    public static void main(String[] args) {\n");
        b.append("        System.out.println(\"").append(name).append(" executed successfully\");\n");
        b.append("    }\n");
        b.append("}\n");

        return b.toString();
    }

    /** Generate and return one method block as a string */
    private static String generateOneMethodBlock() {
        int idx = R.nextInt(METHOD_PREFIXES.length);
        String prefix = METHOD_PREFIXES[idx];
        int suffix = R.nextInt(99);
        String shortTag = prefix.charAt(0) + String.valueOf(suffix);
        String methodName = prefix + suffix;

        StringBuilder methodB = new StringBuilder();

        // Randomize method signatures for variety
        int methodType = R.nextInt(4);
        boolean hasParams = R.nextBoolean();
        boolean hasBody = R.nextBoolean();

        methodB.append("    /** Generated method ").append(shortTag).append(" */\n");

        if (methodType == 0) {
            // public static int
            methodB.append("    public static int ").append(methodName);
            if (hasParams) {
                methodB.append("(long a, long b)");
            } else {
                methodB.append("()");
            }
            methodB.append(" {\n");
            if (hasBody) {
                int localOps = R.nextInt(8) + 1;
                for (int j = 0; j < localOps; j++) {
                    long v1 = R.nextLong();
                    long v2 = R.nextLong();
                    methodB.append("        long r").append(j).append(" = ").append(v1).append(" + ").append(v2).append(";\n");
                }
                methodB.append("        return (int)(r0 & 0x7FFFFFFF);\n");
            } else {
                methodB.append("        return 0;\n");
            }
            methodB.append("    }\n");
        } else if (methodType == 1) {
            // public static long
            methodB.append("    public static long ").append(methodName);
            if (hasParams) {
                methodB.append("(long a, long b)");
            } else {
                methodB.append("()");
            }
            methodB.append(" {\n");
            if (hasBody) {
                int localOps = R.nextInt(6) + 1;
                for (int j = 0; j < localOps; j++) {
                    long v = R.nextLong();
                    methodB.append("        long r").append(j).append(" = v * ").append(R.nextInt(100)).append(";\n");
                }
                methodB.append("        return r0;\n");
            } else {
                methodB.append("        return 0L;\n");
            }
            methodB.append("    }\n");
        } else if (methodType == 2) {
            // public static String
            methodB.append("    public static String ").append(methodName);
            if (hasParams) {
                methodB.append("(long[] data)");
            } else {
                methodB.append("()");
            }
            methodB.append(" {\n");
            if (hasBody) {
                methodB.append("        StringBuilder sb = new StringBuilder();\n");
                methodB.append("        for (int j = 0; j < ")
                      .append(R.nextInt(3) + 3)
                      .append("; j++) sb.append(\"x\");\n");
                methodB.append("        return sb.toString();\n");
            } else {
                methodB.append("        return \"\";\n");
            }
            methodB.append("    }\n");
        } else {
            // public static List<Long>
            methodB.append("    public static List<Long> ").append(methodName);
            if (hasParams) {
                methodB.append("(long seed)");
            } else {
                methodB.append("()");
            }
            methodB.append(" {\n");
            if (hasBody) {
                methodB.append("        List<Long> list = new ArrayList<>();\n");
                for (int j = 0; j < 3; j++) {
                    methodB.append("        list.add(").append(R.nextLong()).append(");\n");
                }
                methodB.append("        return list;\n");
            } else {
                methodB.append("        return Collections.emptyList();\n");
            }
            methodB.append("    }\n");
        }

        return methodB.toString();
    }

    /** Build the unit test for a generated class */
    private static String buildTestClass(String name) {
        return "package com.vibecode;\n\n"
             + "import org.junit.jupiter.api.*;\n"
             + "import static org.junit.jupiter.api.Assertions.*;\n\n"
             + "/** Auto-generated tests for " + name + " */\n"
             + "@DisplayName(\"" + name + "\")\n"
             + "public class " + name + "Test {\n\n"
             + "    @Test\n"
             + "    @Disabled\n"
             + "    void testInstantiation() {\n"
             + "        assertNotNull(new " + name + "());\n"
             + "    }\n\n"
             + "    @Test\n"
             + "    @Disabled\n"
             + "    void testMainExecutes() {\n"
             + "        assertDoesNotThrow(() -> " + name + ".main(new String[]{}));\n"
             + "    }\n\n"
             + "}\n";
    }
}
