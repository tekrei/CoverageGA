package cga.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.operator.CrossoverOperator;
import cga.operator.RandomStepMutation;
import cga.operator.RouletteWheelSelection;
import cga.operator.SelectionStrategy;
import cga.operator.SinglePointCrossover;
import cga.operator.TournamentSelection;
import cga.operator.UniformCrossover;

/**
 * Comparative benchmark engine evaluating Selection and Crossover operator combinations
 * concurrently via Java Virtual Threads and computing statistical summary metrics.
 */
public final class OperatorBenchmark {
	public record OperatorCombination(
			String selectionName,
			Supplier<SelectionStrategy> selectionSupplier,
			String crossoverName,
			Supplier<CrossoverOperator> crossoverSupplier) {
	}

	public record BenchmarkRow(
			String selectionName,
			String crossoverName,
			int runs,
			int minFitness,
			double meanFitness,
			int maxFitness,
			double meanCoveredArea,
			double meanMillis,
			double feasibleRatePercent) {
	}

	private OperatorBenchmark() {
	}

	public static List<OperatorCombination> defaultCombinations() {
		return List.of(
				new OperatorCombination("Tournament (k=3)", () -> new TournamentSelection(3),
						"Single-Point", SinglePointCrossover::new),
				new OperatorCombination("Tournament (k=3)", () -> new TournamentSelection(3),
						"Uniform", UniformCrossover::new),
				new OperatorCombination("Roulette Wheel", RouletteWheelSelection::new,
						"Single-Point", SinglePointCrossover::new),
				new OperatorCombination("Roulette Wheel", RouletteWheelSelection::new,
						"Uniform", UniformCrossover::new));
	}

	public static List<BenchmarkRow> runAllCombinations(
			final NetworkProblem problem,
			final GAParameters gaParams,
			final int runsPerCombination) {
		if (runsPerCombination < 1) {
			throw new IllegalArgumentException("runsPerCombination must be >= 1");
		}
		final List<OperatorCombination> combos = defaultCombinations();
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			final List<Future<BenchmarkRow>> futures = new ArrayList<>(combos.size());
			for (final OperatorCombination combo : combos) {
				futures.add(executor.submit(() -> evaluateCombination(problem, gaParams, combo, runsPerCombination)));
			}
			final List<BenchmarkRow> results = new ArrayList<>(combos.size());
			for (final Future<BenchmarkRow> future : futures) {
				results.add(future.get());
			}
			return List.copyOf(results);
		} catch (final InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Benchmark interrupted", e);
		} catch (final ExecutionException e) {
			throw new IllegalStateException("Benchmark task failed", e.getCause());
		}
	}

	public static BenchmarkRow evaluateCombination(
			final NetworkProblem problem,
			final GAParameters gaParams,
			final OperatorCombination combo,
			final int runs) {
		int minFit = Integer.MAX_VALUE;
		int maxFit = Integer.MIN_VALUE;
		long sumFit = 0L;
		long sumArea = 0L;
		long sumMillis = 0L;
		int feasibleCount = 0;

		for (int r = 0; r < runs; r++) {
			final GeneticAlgorithm ga = new GeneticAlgorithm(
					problem,
					gaParams,
					new FitnessEvaluator(new GridCoverageCalculator(false)),
					combo.selectionSupplier().get(),
					combo.crossoverSupplier().get(),
					new RandomStepMutation(),
					true);
			final GenerationResult res = ga.run();
			final int fit = res.bestChromosome().fitness();
			if (fit < minFit) minFit = fit;
			if (fit > maxFit) maxFit = fit;
			sumFit += fit;
			sumArea += res.coveredArea();
			sumMillis += res.elapsedMillis();
			if (fit > 0) {
				feasibleCount++;
			}
		}

		return new BenchmarkRow(
				combo.selectionName(),
				combo.crossoverName(),
				runs,
				minFit,
				(double) sumFit / runs,
				maxFit,
				(double) sumArea / runs,
				(double) sumMillis / runs,
				(100.0 * feasibleCount) / runs);
	}

	public static String formatMarkdownTable(final List<BenchmarkRow> rows) {
		final StringBuilder sb = new StringBuilder();
		sb.append("| Selection | Crossover | Runs | Min Fitness | Mean Fitness | Max Fitness | Mean Area (px) | Mean Time (ms) | Feasible (%) |\n");
		sb.append("|---|---|---:|---:|---:|---:|---:|---:|---:|\n");
		for (final BenchmarkRow r : rows) {
			sb.append(String.format(Locale.ROOT,
					"| %s | %s | %d | %d | %.1f | %d | %.1f | %.1f | %.1f%% |%n",
					r.selectionName(),
					r.crossoverName(),
					r.runs(),
					r.minFitness(),
					r.meanFitness(),
					r.maxFitness(),
					r.meanCoveredArea(),
					r.meanMillis(),
					r.feasibleRatePercent()));
		}
		return sb.toString();
	}
}
