package cga;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.List;
import javax.swing.SwingUtilities;

import cga.cli.ExperimentRunner;
import cga.engine.GANotifier;
import cga.engine.GeneticAlgorithm;
import cga.engine.OperatorBenchmark;
import cga.engine.OperatorBenchmark.BenchmarkRow;
import cga.io.ResultExporter;
import cga.io.SensorXMLReader;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.ui.CoverageFrame;

/**
 * Unified application entry point supporting automatic GUI / Headless CLI detection.
 */
public final class Main {
	private Main() {
	}

	public static void main(final String[] args) throws Exception {
		if (hasFlag(args, "--help") || hasFlag(args, "-h")) {
			printUsage();
			return;
		}

		final boolean forceCli = hasFlag(args, "--cli")
				|| hasFlag(args, "--file")
				|| hasFlag(args, "--sweep")
				|| hasFlag(args, "--benchmark");

		if (GraphicsEnvironment.isHeadless() || forceCli) {
			runCli(args);
		} else {
			SwingUtilities.invokeLater(CoverageFrame::new);
		}
	}

	private static void runCli(final String[] args) throws Exception {
		if (hasFlag(args, "--sweep")) {
			ExperimentRunner.main(args);
			return;
		}

		final String fileArg = getOption(args, "--file", "sensorler2.xml");
		final String outDirArg = getOption(args, "--out", "output");

		NetworkProblem problem = SensorXMLReader.readFromResource(fileArg);
		ProblemParameters params = problem.parameters();

		final String kArg = getOption(args, "--k", null);
		if (kArg != null) {
			params = params.withKCovered(Integer.parseInt(kArg));
		}

		final String moveArg = getOption(args, "--move", null);
		if (moveArg != null) {
			params = params.withMovementLimit(Integer.parseInt(moveArg));
		}

		problem = problem.withParameters(params);

		final int popSize = Integer.parseInt(getOption(args, "--pop", "50"));
		final int genLimit = Integer.parseInt(getOption(args, "--gen", "100"));
		final float pc = Float.parseFloat(getOption(args, "--pc", "0.75"));
		final float pm = Float.parseFloat(getOption(args, "--pm", "0.1"));
		final GAParameters gaParams = new GAParameters(popSize, genLimit, pc, pm, Math.min(2, popSize - 1));

		final File outDir = new File(outDirArg);
		outDir.mkdirs();
		final String baseName = new File(fileArg).getName().replaceFirst("\\.xml$", "");

		if (hasFlag(args, "--benchmark")) {
			final int runs = Integer.parseInt(getOption(args, "--runs", "5"));
			System.out.println("=== CoverageGA 3.2.0 Operator Benchmark (" + runs + " runs/config) ===");
			System.out.println("Problem : " + fileArg + " | " + params);
			System.out.println("GA      : " + gaParams);

			final List<BenchmarkRow> rows = OperatorBenchmark.runAllCombinations(problem, gaParams, runs);
			System.out.println();
			System.out.println(OperatorBenchmark.formatMarkdownTable(rows));

			final File csvFile = new File(outDir, baseName + "_benchmark.csv");
			final File mdFile = new File(outDir, baseName + "_benchmark.md");
			ResultExporter.exportBenchmarkToCsv(csvFile, rows);
			ResultExporter.exportBenchmarkToMarkdown(mdFile, fileArg, params, gaParams, runs, rows);
			System.out.println("Saved Benchmark CSV : " + csvFile.getPath());
			System.out.println("Saved Benchmark MD  : " + mdFile.getPath());
			return;
		}

		System.out.println("=== CoverageGA 3.2.0 Headless CLI Mode ===");
		System.out.println("Problem : " + fileArg + " | " + params);
		System.out.println("GA      : " + gaParams);

		final GeneticAlgorithm ga = new GeneticAlgorithm(problem, gaParams);
		ga.setNotifier(new GANotifier() {
			@Override
			public void onMessage(final String message) {
				System.out.println("  " + message);
			}
		});

		final GenerationResult result = ga.run();

		final File jsonFile = new File(outDir, baseName + "_result.json");
		final File csvFile = new File(outDir, baseName + "_sensors.csv");

		ResultExporter.exportSummaryToJson(jsonFile, result);
		ResultExporter.exportSensorsToCsv(csvFile, result);

		System.out.println("Saved JSON : " + jsonFile.getPath());
		System.out.println("Saved CSV  : " + csvFile.getPath());
	}

	private static boolean hasFlag(final String[] args, final String flag) {
		for (final String arg : args) {
			if (flag.equalsIgnoreCase(arg)) {
				return true;
			}
		}
		return false;
	}

	private static String getOption(final String[] args, final String key, final String defaultValue) {
		for (int i = 0; i < args.length - 1; i++) {
			if (key.equalsIgnoreCase(args[i])) {
				return args[i + 1];
			}
		}
		return defaultValue;
	}

	private static void printUsage() {
		System.out.println("""
				Usage: java -jar coverage-ga-3.2.0.jar [options]

				Runs in Swing GUI mode automatically when a display is available,
				or falls back to headless CLI mode when no X11/display is detected.

				Options:
				  --cli                 Force headless CLI mode
				  --benchmark           Compare Selection x Crossover operator combinations
				  --runs <int>          Number of runs per operator combination in benchmark (default: 5)
				  --file <path>         Input sensor XML file or resource (default: sensorler2.xml)
				  --k <int>             Override k-covered requirement
				  --move <int>          Override sensor movement limit
				  --pop <int>           Population size (default: 50)
				  --gen <int>           Generation limit (default: 100)
				  --pc <float>          Crossover probability [0..1] (default: 0.75)
				  --pm <float>          Mutation probability [0..1] (default: 0.1)
				  --out <dir>           Output directory for reports/results (default: output)
				  --sweep               Run full multi-parameter batch experiment sweep
				  -h, --help            Show this help message
				""");
	}
}
