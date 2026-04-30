package com.vibecode;

import com.google.common.base.Charsets;
import com.google.common.io.Files;
import org.openjdk.jmh.annotations.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * JMH Benchmark for measuring class generation and build pipeline timing.
 * 
 * Usage:
 *   Warmup:   mvn jmh:run -Djmh.*=org.openjdk.jmh.annotations.Warmup@enabled=true -Djmh.*=org.openjdk.jmh.annotations.Mode@Mode_Timed -Djmh.*=org.openjdk.jmh.annotations.Warmup@iterations=5
 *   Benchmark: mvn jmh:run -Djmh.*=org.openjdk.jmh.annotations.Mode@Mode_Timed -Djmh.*=org.openjdk.jmh.annotations.Fork@fork=2 -Djmh.*=org.openjdk.jmh.annotations.ThreadCount@threadCount=1 -Djmh.iterations=3
 */
@State(Scope.Thread)
@OutputTimeUnit(TimeUnit.SECONDS)
public class BenchmarkMain {

    @Benchmark
    @Measurement(iterations = 3, time = 1, timeUnit = TimeUnit.SECONDS)
    @Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
    @Fork(value = 2, warmupForks = 1)
    public void benchmarkGenerateCompileTest() {
        ClassGenerator generator = new ClassGenerator();
        
        long startTime = System.currentTimeMillis();
        generator.generateClasses(5000);
        long generateTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Generated 5000 classes in " + (generateTime / 1000.0) + " seconds");
        
        long buildStartTime = System.currentTimeMillis();
        int generatedCount = generator.getGeneratedClassCount();
        
        // Run Maven build with timing
        ProcessBuilder pb = new ProcessBuilder();
        pb.command("mvn", "clean", "compile", "test", "-q");
        pb.directory(new File("."));
        pb.inheritIO();
        
        int exitCode = 0;
        try {
            Process process = pb.start();
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
            exitCode = process.waitFor();
        } catch (InterruptedException | IOException e) {
            e.printStackTrace();
        }
        
        long buildTime = System.currentTimeMillis() - buildStartTime;
        System.out.println("Build time for " + generatedCount + " classes: " + (buildTime / 1000.0) + " seconds");
        System.out.println("Total time: " + ((buildTime + generateTime) / 1000.0) + " seconds");
    }
}
