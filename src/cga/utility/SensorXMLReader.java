package cga.utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import cga.data.Hotspot;
import cga.data.Sensor;
import cga.data.SensorInfo;

public class SensorXMLReader {
	private static final Logger LOGGER = Logger.getLogger(SensorXMLReader.class.getName());
	public static final String RESOURCES_DIR = "resources";

	private static int getAttributeValue(final Element element, final String attName) {
		return Integer.parseInt(element.getAttribute(attName).trim());
	}

	public static File resolveResourceFile(final String fileName) {
		final File direct = new File(fileName);
		if (direct.exists()) {
			return direct;
		}
		return new File(RESOURCES_DIR, fileName);
	}

	public static void readSensorInfo(final String fileName) {
		final File file = resolveResourceFile(fileName);
		if (file.exists()) {
			readSensorInfo(file);
			return;
		}
		final String resourcePath = fileName.startsWith("/") ? fileName : "/" + fileName;
		try (InputStream is = SensorXMLReader.class.getResourceAsStream(resourcePath)) {
			if (is == null) {
				LOGGER.log(Level.SEVERE, "Sensor XML resource not found: " + fileName);
				return;
			}
			readSensorInfo(is);
		} catch (final Exception e) {
			LOGGER.log(Level.SEVERE, "Failed to read sensor XML resource: " + fileName, e);
		}
	}

	public static void readSensorInfo(final File sensorFile) {
		try (InputStream is = new FileInputStream(sensorFile)) {
			readSensorInfo(is);
		} catch (final Exception e) {
			LOGGER.log(Level.SEVERE, "Failed to open sensor XML file: " + sensorFile, e);
		}
	}

	public static void readSensorInfo(final InputStream inputStream) {
		final SensorInfo si = SensorInfo.getInstance();
		si.reset();
		try {
			final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
			factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
			factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

			final DocumentBuilder builder = factory.newDocumentBuilder();
			final Document doc = builder.parse(inputStream);
			doc.getDocumentElement().normalize();

			final Element sensorProblem = (Element) doc.getElementsByTagName("SensorProblem").item(0);
			si.parameter.setAreaWidth(getAttributeValue(sensorProblem, "areaWidth"));
			si.parameter.setAreaHeight(getAttributeValue(sensorProblem, "areaHeight"));

			si.parameter.sensorRadius = getAttributeValue((Element) doc.getElementsByTagName("Sensors").item(0), "radius");

			final NodeList sensors = doc.getElementsByTagName("Sensor");
			for (int i = 0; i < sensors.getLength(); i++) {
				final Element element = (Element) sensors.item(i);
				si.addSensor(new Sensor(i, getAttributeValue(element, "x"), getAttributeValue(element, "y")));
			}

			si.parameter.kCovered = getAttributeValue((Element) doc.getElementsByTagName("Hotspots").item(0), "kCovered");

			final NodeList hotspots = doc.getElementsByTagName("Hotspot");
			for (int i = 0; i < hotspots.getLength(); i++) {
				final Element element = (Element) hotspots.item(i);
				si.addHotspot(new Hotspot(i, getAttributeValue(element, "x"), getAttributeValue(element, "y")));
			}
		} catch (final Exception e) {
			LOGGER.log(Level.SEVERE, "Failed to parse sensor XML stream", e);
		}
	}
}
