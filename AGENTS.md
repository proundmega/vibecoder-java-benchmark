# Vibecode Benchmark Suite

## Overview

This benchmark suite measures Java build and compile+test pipeline performance for codebases of varying sizes. It generates thousands of classes programmatically to create large, diverse test scenarios.

## Quick Start

### Installation
```bash
# Ensure Java 17+ is installed
java -version

# Install Maven if not present
curl -sL https://keystore.apache.org/repos/repos/apache/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz | tar xz -C /opt && ln -s /opt/apache-maven-3.9.6/bin/mvn /usr/local/bin/mvn
```

### Generate Classes
```bash
# Generate 5000 classes with ~750 lines each (default)
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="5000 750"

# Generate specific count and line target
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="10000 1000"
```

### Run Build Pipeline
```bash
# Clean build + compile + run tests (for generated project)
cd generated && mvn clean compile test

# Skip tests
mvn clean compile -DskipTests
```

### Run JMH Benchmark
```bash
# Timed benchmark
mvn jmh:run -Djmh.*=org.openjdk.jmh.annotations.Mode@Mode_Timed

# Compare iterations
mvn jmh:cmp results1/results2
```

## Project Structure

```
src/main/java/com/vibecode/
  └── ClassGenerator.java       # Main class generator (creates standalone project)

src/test/java/com/vibecode/
  ├── VibecodeBenchmarkTest.java
  └── VibecodeAppTest.java

benchmarks/
  └── BenchmarkBuild.java       # JMH benchmark for measuring

generated/                      # Created from scratch on each generation run
  ├── pom.xml                   # Standalone Maven project for generated code
  ├── src/main/java/            # Generated .java classes
  └── src/test/java/            # Generated unit tests
```

## Key Dependencies

| Dependency | Version | Purpose |
|------------|---------|---------|
| JUnit 5 | 5.10.1 | Unit testing |
| Mockito | 5.8.0 | Mock validation |
| JMH | 1.37 | Microbenchmark framework |
| Guava | 32.1.3-jre | Utilities (Files, Charsets) |

## Class Generation Patterns

The generator creates classes from 10 algorithm domains:

1. **NUMBER_THEORY** - GCD, primes, Fibonacci, sieve algorithms
2. **STRING_PROCESSING** - Hash, encode, frequency analysis
3. **DATA_STRUCTURE** - Tree, graph, heap operations
4. **SORTING** - QuickSort, mergesort, selection algorithms
5. **SECURITY** - Derive, hash, validate cryptographic primitives
6. **GRAPH** - Adjacency, traversal, pathfinding
7. **ALGORITHM** - Search, recursion, dynamic programming
8. **STATISTICS** - Mean, median, variance, distribution
9. **PROCESSOR** - List/map processing, transformations
10. **TRANSFORMER** - Value mapping, formatting, conversion

## Class Structure Template

Each generated class contains:
- 50+ static constant fields
- Multiple method blocks (64 methods minimum for 750-line target)
- Inner classes: Node<T>, Result
- Main() method for standalone execution
- All computation is **pure** (no I/O, no HTTP, no networking)

## Unit Tests

For every generated class `{ClassName}`:
- `{ClassName}Test.java` tests instantiation
- `{ClassName}RunTest.java` verifies method execution
- `{ClassName}EdgeTest.java` checks boundary conditions

All tests use JUnit 5 + Mockito annotations.

## Common Pitfalls

### Maven Issues
- **Skip tests during generation**: `-DskipTests=true` is auto-set during generation phase
- **Plugin errors**: Ensure all `<plugin>` versions in `pom.xml` are compatible with Java 17

### Java 17+ Requirements
- Must use `-parameters` compiler arg (already configured)
- No reflective access violations
- Varargs must be explicit

### Build Timing Issues
- First build is slow (download dependencies)
- Subsequent builds are fast (use cache)
- Test coverage: Every class gets a test; expect high test count

### Memory Constraints
- Generating 5000 classes: ~5-10MB of source
- Generate in batches if OOM: `arg="500 750"` then `arg="4500 750"`

## Performance Reference (Expected)

| Classes | Lines/Class | Build Time | Test Time | Total |
|---------|-------------|------------|-----------|--------|
| 100     | 750         | ~5s        | ~15s      | ~20s   |
| 500     | 750         | ~15s       | ~45s      | ~60s   |
| 1000    | 750         | ~30s       | ~90s      | ~120s  |
| 5000    | 750         | ~2-5min    | ~5-10min  | ~8-12min |

**Note**: Times vary based on hardware, disk I/O (SSD vs HDD), and Maven cache state.

## Configuration

### pom.xml Customization
- Compiler args: `<arg>-parameters</arg>`
- JMH plugin: `<configuration><includes>.*/Benchmark.*</includes></configuration>`
- Test timeout: Add `testFailureIgnore=true` if needed

### ClassGenerator Customization
```java
// Change output directories
private static final Path GENERATED_SRC = Paths.get("generated/src/main/java/com/vibecode");
private static final Path GENERATED_TEST = Paths.get("generated/src/test/java/com/vibecode");

// Change line targets
int target = Math.min(1000, Math.max(500, Integer.parseInt(args[1])))
```

## Tips

1. **Fast iteration**: Start small: `generate 100 750`, test flow, then scale
2. **Compare builds**: Use `mvn jmh:compare` for baseline vs modified pom.xml
3. **Skip tests**: `mvn clean compile -DskipTests` for build-only timing
4. **Incremental**: Only recompile changed files with default Maven behavior

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `mvn: not found` | Add `mvn` to PATH or use full path |
| Java 11/8 compile error | Change `<maven.compiler.source>` to "17" in pom.xml |
| Build fails during test | Check test dependencies in pom.xml, run `mvn test -DfailIfNoTests=false` |
| OOM during generation | Generate in batches: multiple small invocations |
| "Class not found" | Run `mvn clean compile` before tests |
