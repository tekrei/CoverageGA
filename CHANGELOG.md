# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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

### Changed
- **Immutable Domain Models:** Replaced mutable models and legacy `Vector` collections with Java 17 `record` types and `List`.
- **Dependency Injection:** Replaced global `SensorInfo` Singleton state with explicit `NetworkProblem` instances.
- **Unified Resource Directory:** Consolidated XML problem configurations and DTD into `resources/`.

### Fixed
- Fixed `Circle.setY` coordinate mutation bug, `Circle.getIntersectionPoints` radius formula, and `Chromosome` shallow gene copying.
- Fixed `isKCovered` hotspot evaluation to use sensor sensing radius rather than exact center-point equality.
- Enforced Swing Event Dispatch Thread (EDT) safety and hardened `SensorXMLReader` against XXE attacks.

## [1.0.0] - 2008-05-02

### Added
- Initial academic release accompanying the EC'08 paper *"Optimizing Coverage in a K-Covered and Connected Sensor Network Using Genetic Algorithms"*.
