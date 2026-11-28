package cga.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import cga.model.GenerationResult;
import cga.model.Sensor;

/**
 * Exports optimization results and deployed sensor coordinates to CSV or JSON formats.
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
}
