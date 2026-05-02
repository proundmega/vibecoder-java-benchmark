# Vibecode Benchmark Suite

Measures Java build and compile+test pipeline performance by generating thousands of classes programmatically.

## Prerequisites

- **Java 17+** required
- **Maven** required

Install if needed:
```bash
curl -sL https://keystore.apache.org/repos/repos/apache/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.tar.gz | tar xz -C /opt
ln -s /opt/apache-maven-3.9.6/bin/mvn /usr/local/bin/mvn
```

## Key Commands

### Generate Classes
```bash
# Default: 5000 classes, 750 lines each
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -DskipTests

# Custom: COUNT LINES [CLEAN]
mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="2000 500 true"
```

### Build Pipeline
```bash
# Full pipeline (install Maven → generate → build → test)
./vibecode.sh

# Clean build + compile + tests (skip generation if already generated)
cd generated && mvn clean compile test

# Build only (skip tests)
mvn clean compile -DskipTests
```

### Run Tests
```bash
# All tests
mvn test

# Single test
mvn test -Dtest=ClassNameTest

# Verbose
mvn test -X
```

### JMH Benchmark
```bash
# Run benchmark
mvn jmh:run -Djmh.*=org.openjdk.jmh.annotations.Mode@Mode_Timed -Djmh.iterations=3
```

## Project Structure

| Path | Purpose |
|------|---------|
| `src/main/java/com/vibecode/` | Generator source only (ClassGenerator.java) |
| `src/test/java/` | Generator tests |
| `generated/` | **Standalone Maven project** with generated classes + tests (run Maven here for generated code) |
| `benchmarks/` | JMH benchmark sources (BenchmarkMain.java) |

## Critical Notes

1. **`generated/` is a separate Maven project** with its own `pom.xml`. Run `cd generated && mvn ...` for operations on generated code.

2. **First build is slow** (Maven dependency download). Reuse dependency cache for accurate timing.

3. **Don't regenerate for timing comparisons**. Once `generated/` exists, skip generation: `cd generated && mvn clean compile test`

4. **Tests are `@Disabled` by default**. Run to validate: `mvn test`

5. **5000 classes at 750 lines** = ~8-12 minutes total (gen + build + test). Scale down for quick iteration.

## Troubleshooting

| Issue | Resolution |
|-------|-------------------|
| `mvn: not found` | Install Maven (see Prerequisites) |
| Java version error | Ensure Java 17+: `java -version` |
| Build fails in generated/ | `cd generated && rm -rf ../target && mvn clean compile` |
| OOM during generation | Start with small batches: `... -Dexec.args="100 750"` |
| Test failures | Check reports: `ls generated/target/surefire-reports/*.txt` |
