package benchmarks;

import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.io.*;
import java.nio.file.*;

@State(Scope.Thread)
@Fork(2)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 3, time = 1)
@OutputTimeUnit(java.util.concurrent.TimeUnit.SECONDS)
public class BenchmarkBuild {
    
    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    public void benchmarkGenerateCompileTest(Blackhole bh) throws Exception {
        // Step 1: Generate classes using ClassGenerator programmatically
        long start = System.nanoTime();
        Path src = Paths.get("generated/src/main/java/com/vibecode");
        Path test = Paths.get("generated/src/test/java/com/vibecode");
        Files.createDirectories(src);
        Files.createDirectories(test);
        
        // Clean any previous generated files
        try (var stream = Files.walk(src)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        }
        try (var stream = Files.walk(test)) {
            stream.sorted((a, b) -> b.compareTo(a)).forEach(p -> {
                try { Files.delete(p); } catch (IOException ignored) {}
            });
        }
        
        ThreadLocalRandom R = ThreadLocalRandom.current();
        String[] TAGS = {"NUMBER_THEORY", "STRING_PROCESSING", "DATA_STRUCTURE", "SORTING", "SECURITY", "GRAPH", "ALGORITHM", "STATISTICS", "PROCESSOR", "TRANSFORMER"};
        String[] METHOD_PREFIXES = {"compute", "process", "analyze", "transform", "validate", "build", "generate", "load"};
        int batchSize = 50;
        
        for (int i = 1; i <= batchSize; i++) {
            String tag = TAGS[R.nextInt(TAGS.length)];
            String name = "Class" + tag + "_" + i;
            
            StringBuilder b = new StringBuilder();
            b.append("package com.vibecode;\n\nimport java.util.*;\n\npublic class ").append(name).append(" {\n\n");
            
            for (int k = 1; k <= 50; k++) {
                b.append("    public static final long C").append(k).append(" = 0x");
                b.append(Long.toHexString(k * 0xDEADBEEFL ^ System.nanoTime())).append("L;\n");
            }
            b.append("\n");
            
            int lines = 60;
            int safeLimit = 750 - 15;
            while (lines < safeLimit) {
                String prefix = METHOD_PREFIXES[R.nextInt(METHOD_PREFIXES.length)];
                int suffix = R.nextInt(99);
                b.append("    public static int ").append(prefix).append(suffix).append("() {\n");
                int ops = R.nextInt(8) + 1;
                for (int j = 0; j < ops; j++) {
                    b.append("        long r").append(j).append(" = ").append(R.nextLong()).append(" + ").append(R.nextLong()).append(";\n");
                }
                b.append("        return (int)(r0 & 0x7FFFFFFF);\n    }\n\n");
                lines += ops + 4;
            }
            
            b.append("    public static void main(String[] args) {\n");
            b.append("        System.out.println(\"").append(name).append(" executed successfully\");\n    }\n}\n");
            
            Files.write(src.resolve(name + ".java"), b.toString().getBytes());
            
            String testCode = "package com.vibecode;\n\nimport org.junit.jupiter.api.*;\nimport static org.junit.jupiter.api.Assertions.*;\n\n@TestInstance(TestInstance.Lifecycle.PER_CLASS)\npublic class " + name + "Test {\n\n    @Test\n    void testInstantiation() {\n        assertNotNull(new " + name + "());\n    }\n\n    @Test\n    void testMainExecutes() {\n        assertDoesNotThrow(() -> " + name + ".main(new String[]{}));\n    }\n\n    @Test\n    void testConstantsExist() {\n        assertTrue(" + name + ".C1 > 0);\n    }\n}\n";
            Files.write(test.resolve(name + "Test.java"), testCode.getBytes());
        }
        
        // Ensure pom.xml exists
        String pomPath = "generated/pom.xml";
        Files.createDirectories(Paths.get("generated"));
        if (!Files.exists(Paths.get(pomPath))) {
            // Read pom from ClassGenerator or create default
            String defaultPom = """
                <?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                    xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                    <modelVersion>4.0.0</modelVersion>
                    <groupId>com.vibecode</groupId>
                    <artifactId>generated</artifactId>
                    <version>1.0-SNAPSHOT</version>
                    <packaging>jar</packaging>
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
                                    <compilerArgs><arg>-parameters</arg></compilerArgs>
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
            Files.write(Paths.get(pomPath), defaultPom.getBytes());
        }
        
        long genTime = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Generated " + batchSize + " classes in " + genTime + "ms");
        
        // Step 2: Measure Maven compile in generated/ project
        start = System.nanoTime();
        ProcessBuilder pb = new ProcessBuilder("mvn", "clean", "compile", "test", "-q");
        pb.directory(new File("generated"));
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        pb.redirectInput(ProcessBuilder.Redirect.INHERIT);
        
        Process p = pb.start();
        boolean finished = p.waitFor(300, java.util.concurrent.TimeUnit.SECONDS);
        
        long compileTestTime = (System.nanoTime() - start) / 1_000_000;
        if (!finished) {
            p.destroyForcibly();
        }
        bh.consume(compileTestTime);
    }
    
    @Benchmark
    public void baselineEmpty() {
        // Do nothing
    }
}
