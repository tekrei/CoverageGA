# CoverageGA 3.0.0 (Modular Java 17+ Edition)

This repository contains the modular, parallel, and headless-capable Java 17+ refactoring of **Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms** by Yildirim et al. (EC'08).

## Project Structure
```text
CoverageGA/
├── pom.xml                        # Maven build & JUnit 5 configuration (v3.0.0)
├── resources/                     # Shared XML sensor network problems & DTD
│   ├── sensor.xml
│   ├── sensorler.xml
│   ├── sensorler2.xml
│   └── sensor.dtd
├── src/main/java/cga/
│   ├── model/                     # Immutable records & domain models (Problem, Sensor, Hotspot, Chromosome)
│   ├── engine/                    # Parallel GeneticAlgorithm, FitnessEvaluator, Grid & Image CoverageCalculators
│   ├── operator/                  # Pluggable Selection, Crossover & Mutation strategies
│   ├── io/                        # Secure XML reader & CSV/JSON result exporter
│   ├── ui/                        # Swing GUI (CoverageFrame, AreaPanel, ParameterPanel)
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

# Run the GUI application
java -jar target/coverage-ga-3.0.0.jar
```

### Using `javac` / `java` (Without Maven)
```bash
# Compile all main Java source files
mkdir -p bin
javac -d bin -sourcepath src/main/java src/main/java/cga/ui/CoverageFrame.java src/main/java/cga/cli/ExperimentRunner.java

# Run the GUI application
java -cp bin:resources cga.ui.CoverageFrame
```
*(On Windows, replace `:` with `;` in the classpath: `java -cp bin;resources cga.ui.CoverageFrame`)*

### Running Batch Experiments (CLI)
```bash
# Run parameter sensitivity & k-coverage experiments
java -cp bin:resources cga.cli.ExperimentRunner
```

## Citation
**_K. S. Yildirim, T. E. Kalayci, A. Ugur, Optimizing coverage in a K-covered and connected sensor network using genetic algorithms, In Proc. of the 9th WSEAS Int. Conf. on Evolutionary Computing (EC'08), WSEAS, May 2008, pages 21-26, ISBN: 978-960-6766-58-9_**.

## LICENSE

This project is licensed under the [GNU General Public License v3.0](./LICENSE).
