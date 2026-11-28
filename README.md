# CoverageGA 3.1.0

Modular, parallel, and headless-capable Java 17+ implementation of **Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms** by Yildirim et al. (EC'08).

## Project Structure
```text
CoverageGA/
├── pom.xml                        # Maven build & JUnit 5 configuration (v3.0.0)
├── CHANGELOG.md                   # Version history
├── resources/                     # Shared XML sensor network problems & DTD
│   ├── sensor.xml
│   ├── sensorler.xml
│   ├── sensorler2.xml
│   └── sensor.dtd
├── src/main/java/cga/
│   ├── Main.java                  # Unified GUI / Headless CLI entry point
│   ├── model/                     # Immutable records & domain models
│   ├── engine/                    # Parallel GeneticAlgorithm, FitnessEvaluator, GridCoverageCalculator
│   ├── operator/                  # Pluggable Selection, Crossover & Mutation strategies
│   ├── io/                        # Secure XML reader & CSV/JSON result exporter
│   ├── ui/                        # Swing GUI (CoverageFrame, AreaPanel, ConvergencePanel, ParameterPanel)
│   └── cli/                       # Batch parameter-sweep experiment runner
└── src/test/java/cga/             # JUnit 5 unit & integration tests
```

## Build & Run

### Prerequisites
- **Java Development Kit (JDK) 17** or higher
- **Apache Maven 3.8+** (optional, if building with Maven)

### Using Maven
```bash
# Run unit tests, compile, and package into an executable JAR
mvn clean package

# Launch GUI (or automatically run CLI if no X11/display is available)
java -jar target/coverage-ga-3.1.0.jar
```

### Headless CLI Options
```bash
# Run optimization on a specific XML problem and export JSON/CSV results
java -jar target/coverage-ga-3.1.0.jar --cli --file sensorler.xml --k 2 --move 5 --pop 60 --gen 150 --out output

# Run full multi-parameter batch experiment sweep
java -jar target/coverage-ga-3.1.0.jar --sweep

# Show all CLI flags
java -jar target/coverage-ga-3.1.0.jar --help
```

### Using `javac` / `java` (Without Maven)
```bash
mkdir -p bin
find src/main/java -name "*.java" > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
java -cp bin:resources cga.Main
```
*(On Windows, replace `:` with `;` in the classpath: `java -cp bin;resources cga.Main`)*

## Citation
**_K. S. Yildirim, T. E. Kalayci, A. Ugur, Optimizing coverage in a K-covered and connected sensor network using genetic algorithms, In Proc. of the 9th WSEAS Int. Conf. on Evolutionary Computing (EC'08), WSEAS, May 2008, pages 21-26, ISBN: 978-960-6766-58-9_**.

## LICENSE

This project is licensed under the [GNU General Public License v3.0](./LICENSE).
