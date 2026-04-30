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
        // Step 1: Generate classes
        long start = System.nanoTime();
        Path src = Paths.get("src/main/java/com/vibecode");
        Files.createDirectories(src);
        
        StringBuilder gen = new StringBuilder();
        gen.append("package com.vibecode;\n");
        gen.append("public class BenchmarkGen { int run() { return 1; } }\n");
        Files.write(src.resolve("BenchmarkGen.java"), gen.getBytes());
        
        long genTime = (System.nanoTime() - start) / 1_000_000;
        
        // Step 2: Measure Maven compile
        start = System.nanoTime();
        ProcessBuilder pb = new ProcessBuilder("mvn", "compile", "test", "-DskipTests", "-q");
        pb.directory(new File("target"));
        pb.redirectError(ProcessBuilder.Redirect.INHERIT);
        pb.redirectInput(ProcessBuilder.Redirect.INHERIT);
        
        Process p = pb.start();
        p.waitFor();
        
        long compileTestTime = (System.nanoTime() - start) / 1_000_000;
        bh.consume(compileTestTime);
    }
    
    @Benchmark
    public void baselineEmpty() {
        // Do nothing
    }
}
