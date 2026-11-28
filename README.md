# CoverageGA (Modernized Java 17+ Edition)

This repository contains the modernized and optimized source code of **Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms** by Yildirim et al. (EC'08).

## Project Structure
- `src/cga/` — Java source packages (`data`, `ga`, `ui`, `utility`, `test`)
- `resources/` — Shared XML sensor configurations (`sensor.xml`, `sensorler.xml`, `sensorler2.xml`, `sensor.dtd`)
- `pom.xml` — Maven build configuration targeting Java 17

## Build & Run

### Prerequisites
- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.8+** (optional, if building with Maven)

### Using Maven
```bash
# Compile and package into an executable JAR
mvn clean package

# Run the GUI application
java -jar target/coverage-ga-2.0.0.jar
```

### Using `javac` / `java` (Without Maven)
```bash
# Compile all Java source files
mkdir -p bin
javac -d bin -sourcepath src src/cga/CoverageFrame.java src/cga/test/*.java

# Run the GUI application
java -cp bin:resources cga.CoverageFrame
```
*(On Windows, replace `:` with `;` in the classpath: `java -cp bin;resources cga.CoverageFrame`)*

### Running Batch Experiments (CLI)
```bash
# Parameter sensitivity experiments
java -cp bin:resources cga.test.GATest

# K-coverage and movement limit experiments
java -cp bin:resources cga.test.GASTest
```

## Citation
**_K. S. Yildirim, T. E. Kalayci, A. Ugur, Optimizing coverage in a K-covered and connected sensor network using genetic algorithms, In Proc. of the 9th WSEAS Int. Conf. on Evolutionary Computing (EC'08), WSEAS, May 2008, pages 21-26, ISBN: 978-960-6766-58-9_**.
