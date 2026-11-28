package cga.cli;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import cga.engine.GeneticAlgorithm;
import cga.io.ResultExporter;
import cga.io.SensorXMLReader;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;

/**
 * Headless CLI batch runner executing parameter-sweep scenarios on Java Virtual Threads.
 */
public class ExperimentRunner {
	private record ScenarioReport(String tag, GenerationResult result) {
	}

	public static void main(final String[] args) throws Exception {
		final NetworkProblem baseProblem = SensorXMLReader.readFromResource("sensorler2.xml");
		final File outDir = new File("tests/batch-results");
		outDir.mkdirs();

		IO.println("=== Running CoverageGA 3.3.0 Headless Parameter Sweep (Virtual Threads) ===");
		final int[] kValues = { 1, 2, 3 };
		final int[] movementLimits = { 1, 3, 5 };

		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			final List<Future<ScenarioReport>> futures = new ArrayList<>();

			for (final int k : kValues) {
				for (final int moveLimit : movementLimits) {
					futures.add(executor.submit(() -> {
						final ProblemParameters params = baseProblem.parameters()
								.withKCovered(k)
								.withMovementLimit(moveLimit);
						final NetworkProblem problem = baseProblem.withParameters(params);
						final GAParameters gaParams = new GAParameters(100, 200, 0.75f, 0.05f, 2);

						final GeneticAlgorithm ga = new GeneticAlgorithm(problem, gaParams);
						final GenerationResult result = ga.run();

						final String tag = "k" + k + "_move" + moveLimit;
						ResultExporter.exportSummaryToJson(new File(outDir, tag + ".json"), result);
						ResultExporter.exportSensorsToCsv(new File(outDir, tag + ".csv"), result);
						return new ScenarioReport(tag, result);
					}));
				}
			}

			for (final Future<ScenarioReport> future : futures) {
				final ScenarioReport report = future.get();
				final GenerationResult res = report.result();
				IO.println(String.format("Scenario %-12s -> Fitness: %10d | Area: %6d | Time: %4d ms",
						report.tag(), res.bestChromosome().fitness(), res.coveredArea(), res.elapsedMillis()));
			}
		}
	}
}
