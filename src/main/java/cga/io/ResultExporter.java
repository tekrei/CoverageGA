package cga.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

import cga.engine.OperatorBenchmark;
import cga.engine.OperatorBenchmark.BenchmarkRow;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Exports optimization results, deployed sensor coordinates, and operator benchmark reports
 * to CSV, JSON, and Markdown formats.
 */
public final class ResultExporter {
	private ResultExporter() {
	}

	public static void exportSensorsToCsv(final File file, final GenerationResult result) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			writer.write("sensor_id,x,y,custom_radius\n");
			for (final Sensor s : result.deployedSensors()) {
				writer.write(s.id() + "," + s.x() + "," + s.y() + "," + s.radius() + "\n");
			}
		}
	}

	public static void exportSummaryToJson(final File file, final GenerationResult result) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			writer.write("{\n");
			writer.write("  \"generation\": " + result.generation() + ",\n");
			writer.write("  \"fitness\": " + result.bestChromosome().fitness() + ",\n");
			writer.write("  \"coveredArea\": " + result.coveredArea() + ",\n");
			writer.write("  \"elapsedMillis\": " + result.elapsedMillis() + ",\n");
			writer.write("  \"sensors\": [\n");
			final List<Sensor> sensors = result.deployedSensors();
			for (int i = 0; i < sensors.size(); i++) {
				final Sensor s = sensors.get(i);
				writer.write("    {\"id\": " + s.id() + ", \"x\": " + s.x() + ", \"y\": " + s.y()
						+ ", \"customRadius\": " + s.radius() + "}");
				writer.write(i < sensors.size() - 1 ? ",\n" : "\n");
			}
			writer.write("  ]\n");
			writer.write("}\n");
		}
	}

	public static void exportBenchmarkToCsv(final File file, final List<BenchmarkRow> rows) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			writer.write("selection,crossover,runs,min_fitness,mean_fitness,max_fitness,mean_covered_area,mean_elapsed_ms,feasible_rate_pct\n");
			for (final BenchmarkRow r : rows) {
				writer.write(String.format(Locale.ROOT,
						"\"%s\",\"%s\",%d,%d,%.2f,%d,%.2f,%.2f,%.2f%n",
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
		}
	}

	public static void exportBenchmarkToMarkdown(
			final File file,
			final String problemLabel,
			final ProblemParameters params,
			final GAParameters gaParams,
			final int runs,
			final List<BenchmarkRow> rows) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			writer.write("# CoverageGA Operator Benchmark Report\n\n");
			writer.write("- **Problem:** `" + problemLabel + "`\n");
			writer.write("- **Network Parameters:** `" + params + "`\n");
			writer.write("- **GA Parameters:** `" + gaParams + "`\n");
			writer.write("- **Runs per Combination:** " + runs + "\n\n");
			writer.write(OperatorBenchmark.formatMarkdownTable(rows));
		}
	}
}
