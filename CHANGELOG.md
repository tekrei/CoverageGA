# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.0.0] - 2026-11-28

### Added
- **Modular Architecture:** Reorganized codebase into `cga.model`, `cga.engine`, `cga.operator`, `cga.io`, `cga.ui`, and `cga.cli` packages under standard Maven layout (`src/main/java`, `src/test/java`).
- **Headless Coverage Engine:** Added `CoverageCalculator` strategy interface and `GridCoverageCalculator` to compute covered area without `java.awt` dependencies.
- **Parallel Fitness Evaluation:** Enabled multi-core parallel population evaluation using parallel streams in `GeneticAlgorithm`.
- **Pluggable GA Operators:** Added `SelectionStrategy` (`TournamentSelection`), `CrossoverOperator` (`SinglePointCrossover`, `UniformCrossover`), and `MutationOperator` (`RandomStepMutation`).
- **Result Export & CLI Runner:** Added `ResultExporter` (JSON and CSV output) and headless `ExperimentRunner` for parameter-sweep benchmarks.
- **Unit Testing:** Added JUnit 5 test suite (`GeneticAlgorithmTest`).

### Changed
- **Immutable Domain Models:** Replaced mutable models and legacy `Vector` collections with Java 17 `record` types (`Movement`, `Hotspot`, `Sensor`, `ProblemParameters`, `GAParameters`, `GenerationResult`) and `List`.
- **Dependency Injection:** Replaced global `SensorInfo` Singleton state with explicit `NetworkProblem` instances passed via constructors.
- **Unified Resource Directory:** Consolidated XML problem configurations and DTD into `resources/` with dual filesystem and classpath loading.

### Fixed
- **Geometry & Cloning Bugs:** Fixed `Circle.setY` mutating `x` coordinate, `Circle.getIntersectionPoints` radius-squared formula, and `Chromosome` shallow gene copying.
- **K-Coverage Evaluation:** Fixed hotspot coverage validation to evaluate sensor sensing radius (`distanceSq <= radius^2`) rather than exact center-point equality.
- **Elitism Side-Effects:** Prevented `elitism` from mutating initial sensor coordinates across generations.
- **Swing Thread Safety & XML Security:** Enforced Event Dispatch Thread (EDT) updates via `SwingUtilities.invokeLater` and disabled external DTD/XXE processing in `SensorXMLReader`.

## [1.0.0] - 2008-05-02

### Added
- Initial academic release accompanying the EC'08 paper *"Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms"*.
- Swing GUI (`CoverageFrame`, `ParameterPanel`, `AreaPanel`) and pixel-based coverage evaluation.