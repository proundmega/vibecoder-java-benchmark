# Vibecode Benchmark Suite

Measures Java build/compile+test pipeline performance by generating thousands of Java classes programmatically.

## Mandatory Methodology: IPEE

All coding sessions must use the IPEE methodology (from `ai/prompt/IPEE_methodology.md`):

1. **Identify**: Define problem, inputs, outputs, constraints, edge cases
2. **Plan**: Brainstorm solutions, evaluate complexity, select strategy
3. **Execute**: Implement with best practices, clear responsibilities
4. **Evaluate**: Test against expected outcomes, gather feedback

Skipping any step is **not permitted**.

## Prerequisites

- Java 17+
- Maven

## Entry Point & Output

**Generator**: `ClassGenerator.java` entry point  
**Output location for generated classes**: `target/generation/test/` (NOT `generated/`)

Generator CLI: `mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -Dexec.args="COUNT LINES [OUTPUT_DIR]"`

## Commands

| Goal | Command |
|------|---------|
| Full pipeline (gen → clean → compile → test) | `./vibecode.sh` |
| Generate classes (default: 100, 80 lines) | `mvn compile exec:java -Dexec.mainClass="com.vibecode.ClassGenerator" -DskipTests` |
| Single run: run + compile + test (no gen) | `mvn clean compile test` |
| Build only (skip tests) | `mvn clean compile -DskipTests` |
| Run a single test | `mvn test -Dtest=ClassNameTest` |
| JMH timed benchmark | `mvn jmh:run` |

## Test Tips

- Generated tests are disabled by default  
- Run all tests visible: `mvn test -DfailIfNoTests=false`  
- Build-time reports: `mvn test -Dsurefire.reportNameSuffix=results`

## JMH Configuration

`pom.xml` matches JMH patterns: `<includes>.*/Benchmark.*</includes>`

## Performance

- 100 classes @ 750 lines: ~20s subsequent build/test  
- 5000 classes @ 750 lines: ~8-12 min subsequent build/test

## Critical Notes

1. Generated classes use pure computation only (no I/O, HTTP, networking)
2. Each class: 50+ static constants, 64+ methods, inner classes Node<T>, Result, main() method
3. OOM risk: generate in small batches (e.g., 100) if memory constrained
4. CI optimization: use `mvn --batch-mode` for faster runs
5. Clean failures: `vibecode.sh` uses `set -e` for immediate exit on any failure
6. **Generated classes default to `generated/` directory** (can be overridden with `[OUTPUT_DIR]` arg)
7. **Use `--release 17` instead of `-source 17 -target 17`** in pom.xml to fix system modules location warnings
