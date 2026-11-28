package cga.io;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import cga.model.Hotspot;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Serializes a {@link NetworkProblem} (including interactively edited or GA-deployed sensors)
 * back into the standard SensorProblem XML format.
 */
public final class SensorXMLWriter {
	private SensorXMLWriter() {
	}

	public static void writeToFile(final File file, final NetworkProblem problem) throws IOException {
		writeToFile(file, problem.parameters(), problem.initialSensors(), problem.hotspots());
	}

	public static void writeToFile(
			final File file,
			final ProblemParameters params,
			final List<Sensor> sensors,
			final List<Hotspot> hotspots) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
			writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
			writer.write("<SensorProblem areaWidth=\"" + params.areaWidth()
					+ "\" areaHeight=\"" + params.areaHeight() + "\">\n");

			writer.write("\t<Sensors radius=\"" + params.sensorRadius() + "\">\n");
			if (sensors != null) {
				for (final Sensor s : sensors) {
					final int x = Math.round(s.x());
					final int y = Math.round(s.y());
					if (s.radius() > 0 && s.radius() != params.sensorRadius()) {
						writer.write("\t\t<Sensor x=\"" + x + "\" y=\"" + y + "\" radius=\"" + s.radius() + "\" />\n");
					} else {
						writer.write("\t\t<Sensor x=\"" + x + "\" y=\"" + y + "\" />\n");
					}
				}
			}
			writer.write("\t</Sensors>\n");

			writer.write("\t<Hotspots kCovered=\"" + params.kCovered() + "\">\n");
			if (hotspots != null) {
				for (final Hotspot h : hotspots) {
					writer.write("\t\t<Hotspot x=\"" + Math.round(h.x()) + "\" y=\"" + Math.round(h.y()) + "\" />\n");
				}
			}
			writer.write("\t</Hotspots>\n");
			writer.write("</SensorProblem>\n");
		}
	}
}
