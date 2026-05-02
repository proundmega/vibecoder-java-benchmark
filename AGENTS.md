# Vibecode Benchmark Suite

Measures Java build and compile+test pipeline performance by generating thousands of classes programmatically.

## Quick Setup

**Prerequisites:**
- Java 17+ (`java -version`)
- Maven (`mvn --version`)

Install Maven if needed:
```bash
curl -sL https://keystore.apache.org/repos/repos/apache/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-binaries/apache-maven-3.9.6-bin.tar.gz | tar xz -C /opt
ln -s /opt/apache-maven-3.9.6/bin/mvn /usr/local/bin/mvn
```

## Core Commands

### Generate Classes
```bash
# Default: 100 classes, 80 lines each
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -DskipTests

# Custom: COUNT LINES
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="500 750"
```

### Build Pipeline
```bash
# Full pipeline: install Maven → generate → clean → compile → test
./vibecode.sh

# Clean + compile + test (skip generation if already generated)
mvn clean compile test

# Build only (skip tests)
mvn clean compile -DskipTests
```

## Testing

```bash
# All tests (generated tests are @Disabled by default)
mvn test

# Single test
mvn test -Dtest=ClassNameTest

# Verbose output
mvn test -X

# View reports
mvn test -Dsurefire.reportNameSuffix=results
```

## JMH Benchmark

```bash
# Run benchmark (timed mode)
mvn jmh:run

# Compare iterations
mvn jmh:cmp results1/results2
```

## Architecture

```
src/main/java/com/vibecode/      # ClassGenerator.java (entrypoint)
src/test/java/                   # Generator tests + generated tests
benchmarks/                      # JMH benchmarks (BenchmarkMain.java, BenchmarkBuild.java)
target/generation/test/          # GENERATED CLASSES OUTPUT LOCATION
```

## Critical Warnings

**⚠️ Generated files go to `target/generation/test/`, NOT `generated/`**

Generated classes are pure computation only (no I/O, HTTP, networking). Each class contains:
- 50+ static constant fields
- 64+ methods
- Inner classes: Node<T>, Result
- Main() method for standalone execution

## Performance Reference

| Classes | Lines/Class | Total Time (subsequent builds) |
|---------|-------------|--------------------------------|
| 100     | 750         | ~20s                           |
| 5000    | 750         | ~8-12 min                      |

## Tips

1. Start small: `... -Dexec.args="100 750"` before scaling
2. Skip generation for builds: generated classes persist in `target/generation/test/`
3. OOM protection: generate in small batches if memory constrained
4. Skip tests for build timing: `mvn clean compile -DskipTests`

## Troubleshooting

| Issue | Solution |
|-------|----------|
| `mvn: not found` | Install Maven: `./vibecode.sh` handles it |
| Java version error | Ensure Java 17+: `java -version` |
| Build fails | Run `mvn clean` first |
| OOM | Generate in smaller batches (e.g., 100 classes) |
| Test failures | Generated tests are `@Disabled` by default; run `mvn test -DfailIfNoTests=false` |
