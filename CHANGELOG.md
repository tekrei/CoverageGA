# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.3.0] - 2026-11-28

### Changed
- **Java 25 LTS Upgrade:** Updated Maven compiler target/release and GitHub Actions CI/CD workflows (`release.yml`, `security.yml`) to **JDK 25**.
- **Virtual Threads Concurrency:** Modernized `OperatorBenchmark`, `ExperimentRunner`, `CoverageFrame`, and `BenchmarkDialog` to use Java Virtual Threads (`Executors.newVirtualThreadPerTaskExecutor()` and `Thread.ofVirtual()`).
- **Modern Java 25 Language Idioms:** Adopted unnamed lambda/catch variables (`_`), pattern matching in `SensorDrawUtility`, and modern `IO.println` console output in `Main` and `ExperimentRunner`.

## [3.2.0] - 2026-11-28

### Added
- **Interactive Canvas Editing (`AreaPanel`):** Click to add sensors or hotspots, drag nodes to reposition them in real time, and right-click to remove nodes directly on the map.
- **XML Export (`SensorXMLWriter`):** Export initial, edited, or GA-optimized sensor deployments back into valid `<SensorProblem>` XML files from the GUI.
- **Operator Benchmark & Comparison Report (`OperatorBenchmark`, `BenchmarkDialog`):** Compare *Tournament vs. Roulette Wheel* selection and *Single-Point vs. Uniform* crossover across multiple runs with statistical metrics (min/mean/max fitness, covered area, runtime, feasibility rate) and CSV/Markdown report export, accessible from both GUI and CLI (`--benchmark`).

### Changed
- Upgraded Maven plugins (`maven-surefire-plugin` 3.6.1, `maven-jar-plugin` 3.5.1), JUnit Jupiter (6.1.3), and GitHub Actions workflows (`checkout@v7`, `setup-java@v6`, `codeql-action@v4`).

## [3.1.0] - 2026-11-28

### Added
- **Unified Entry Point (`cga.Main`):** Automatically launches Swing GUI when a display is available or falls back to headless CLI mode (`--cli`, `--file`, `--sweep`, `--help`) without throwing `HeadlessException`.
- **Heterogeneous Sensor Support:** Individual `<Sensor>` nodes can optionally override the default sensing radius via a `radius` attribute.
- **Boundary Clamping:** Sensor movements are clamped within `[0, areaWidth]` and `[0, areaHeight]` during deployment (`clampToBounds`).
- **K-Coverage Heatmap & Link Overlays:** Added multi-level coverage depth matrix (`computeCoverageDepthGrid`), K-coverage heatmap rendering, and communication graph link overlays in `AreaPanel`.
- **Live Convergence Chart:** Added `ConvergencePanel` plotting best fitness across generations in real time.
- **Roulette Wheel Selection & UI Selectors:** Added `RouletteWheelSelection` supporting negative penalty fitness values and UI dropdown selectors for selection and crossover operators.

## [3.0.0] - 2026-11-28

### Added
- **Modular Architecture:** Reorganized codebase into `cga.model`, `cga.engine`, `cga.operator`, `cga.io`, `cga.ui`, and `cga.cli` packages under standard Maven layout.
- **Headless Coverage Engine:** Added `CoverageCalculator` strategy interface and `GridCoverageCalculator` to compute covered area without `java.awt` dependencies.
- **Parallel Fitness Evaluation:** Enabled multi-core parallel population evaluation using parallel streams in `GeneticAlgorithm`.
- **Pluggable GA Operators:** Added `SelectionStrategy` (`TournamentSelection`), `CrossoverOperator` (`SinglePointCrossover`, `UniformCrossover`), and `MutationOperator` (`RandomStepMutation`).
- **Result Export & Unit Tests:** Added `ResultExporter` (JSON and CSV) and JUnit 5 test suite (`GeneticAlgorithmTest`).

## [1.0.0] - 2008-05-02

### Added
- Initial academic release accompanying the EC'08 paper *"Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms"*.
