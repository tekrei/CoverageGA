package cga;

import java.awt.GraphicsEnvironment;
import java.io.File;
import javax.swing.SwingUtilities;

import cga.cli.ExperimentRunner;
import cga.engine.GANotifier;
import cga.engine.GeneticAlgorithm;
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
				|| hasFlag(args, "--sweep");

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

		System.out.println("=== CoverageGA 3.1.0 Headless CLI Mode ===");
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

		final File outDir = new File(outDirArg);
		outDir.mkdirs();
		final String baseName = new File(fileArg).getName().replaceFirst("\\.xml$", "");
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
				Usage: java -jar coverage-ga-3.1.0.jar [options]

				Runs in Swing GUI mode automatically when a display is available,
				or falls back to headless CLI mode when no X11/display is detected.

				Options:
				  --cli                 Force headless CLI mode
				  --file <path>         Input sensor XML file or resource (default: sensorler2.xml)
				  --k <int>             Override k-covered requirement
				  --move <int>          Override sensor movement limit
				  --pop <int>           Population size (default: 50)
				  --gen <int>           Generation limit (default: 100)
				  --pc <float>          Crossover probability [0..1] (default: 0.75)
				  --pm <float>          Mutation probability [0..1] (default: 0.1)
				  --out <dir>           Output directory for JSON/CSV results (default: output)
				  --sweep               Run full multi-parameter batch experiment sweep
				  -h, --help            Show this help message
				""");
	}
}
