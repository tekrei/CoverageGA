package cga.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import cga.model.Hotspot;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Secure, stateless XML parser producing immutable {@link NetworkProblem} instances.
 * Supports optional per-sensor radius attribute for heterogeneous sensor networks.
 */
public final class SensorXMLReader {
	public static final String RESOURCES_DIR = "resources";

	private SensorXMLReader() {
	}

	private static int getIntAttr(final Element element, final String name, final int defaultValue) {
		final String val = element.getAttribute(name);
		if (val == null || val.isBlank()) {
			return defaultValue;
		}
		return Integer.parseInt(val.trim());
	}

	public static File resolveResourceFile(final String fileName) {
		final File direct = new File(fileName);
		if (direct.exists()) {
			return direct;
		}
		return new File(RESOURCES_DIR, fileName);
	}

	public static NetworkProblem readFromResource(final String fileName) throws IOException {
		final File file = resolveResourceFile(fileName);
		if (file.exists()) {
			return readFromFile(file);
		}
		final String resourcePath = fileName.startsWith("/") ? fileName : "/" + fileName;
		try (InputStream is = SensorXMLReader.class.getResourceAsStream(resourcePath)) {
			if (is == null) {
				throw new IOException("Sensor XML resource not found: " + fileName);
			}
			return readFromStream(is);
		}
	}

	public static NetworkProblem readFromFile(final File file) throws IOException {
		try (InputStream is = new FileInputStream(file)) {
			return readFromStream(is);
		}
	}

	public static NetworkProblem readFromStream(final InputStream inputStream) throws IOException {
		try {
			final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

			final DocumentBuilder builder = factory.newDocumentBuilder();
			final Document doc = builder.parse(inputStream);
			doc.getDocumentElement().normalize();

			final Element root = (Element) doc.getElementsByTagName("SensorProblem").item(0);
			final int width = getIntAttr(root, "areaWidth", 400);
			final int height = getIntAttr(root, "areaHeight", 400);

			final Element sensorsEl = (Element) doc.getElementsByTagName("Sensors").item(0);
			final int defaultRadius = getIntAttr(sensorsEl, "radius", 50);

			final Element hotspotsEl = (Element) doc.getElementsByTagName("Hotspots").item(0);
			final int kCovered = hotspotsEl != null ? getIntAttr(hotspotsEl, "kCovered", 1) : 1;

			final ProblemParameters params = new ProblemParameters(width, height, defaultRadius, kCovered, 3, true);

			final NodeList sensorNodes = doc.getElementsByTagName("Sensor");
			final List<Sensor> sensors = new ArrayList<>(sensorNodes.getLength());
			for (int i = 0; i < sensorNodes.getLength(); i++) {
				final Element el = (Element) sensorNodes.item(i);
				final int customRadius = getIntAttr(el, "radius", -1);
				sensors.add(new Sensor(i, getIntAttr(el, "x", 0), getIntAttr(el, "y", 0), customRadius));
			}

			final List<Hotspot> hotspots = new ArrayList<>();
			if (hotspotsEl != null) {
				final NodeList hotspotNodes = doc.getElementsByTagName("Hotspot");
				for (int i = 0; i < hotspotNodes.getLength(); i++) {
					final Element el = (Element) hotspotNodes.item(i);
					hotspots.add(new Hotspot(i, getIntAttr(el, "x", 0), getIntAttr(el, "y", 0)));
				}
			}

			return new NetworkProblem(params, sensors, hotspots);
		} catch (final IOException e) {
			throw e;
		} catch (final Exception e) {
			throw new IOException("Failed to parse sensor XML stream", e);
		}
	}
}
