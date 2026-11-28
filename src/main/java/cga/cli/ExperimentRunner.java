package cga.cli;

import java.io.File;
import cga.engine.GeneticAlgorithm;
import cga.io.ResultExporter;
import cga.io.SensorXMLReader;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;

/**
 * Headless CLI batch runner replacing legacy GATest / GASTest scripts.
 */
public class ExperimentRunner {
	public static void main(final String[] args) throws Exception {
		final NetworkProblem baseProblem = SensorXMLReader.readFromResource("sensorler2.xml");
		final File outDir = new File("tests/batch-results");
		outDir.mkdirs();

		System.out.println("=== Running CoverageGA 3.1.0 Headless Parameter Sweep ===");
		final int[] kValues = { 1, 2, 3 };
		final int[] movementLimits = { 1, 3, 5 };

		for (final int k : kValues) {
			for (final int moveLimit : movementLimits) {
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

				System.out.printf("Scenario %-12s -> Fitness: %10d | Area: %6d | Time: %4d ms%n",
						tag, result.bestChromosome().fitness(), result.coveredArea(), result.elapsedMillis());
			}
		}
	}
}
