package cga.utility;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Vector;
import javax.swing.JComponent;

import cga.data.Circle;
import cga.data.Hotspot;
import cga.data.Sensor;
import cga.data.SensorInfo;

public class SensorDrawUtility {
	private static void drawHotspot(final int radius, final Graphics2D g2d, final Hotspot hotspot) {
		final double diameter = radius * 2.0;
		final Ellipse2D.Double elips = new Ellipse2D.Double(hotspot.getX() - radius, hotspot.getY() - radius,
				diameter, diameter);
		g2d.setColor(Color.BLUE);
		g2d.draw(elips);
		drawPoint(g2d, hotspot.getPoint());
	}

	public static void drawHotspots(final Graphics2D g2d, final int radius, final List<Hotspot> hotspots) {
		if (hotspots == null) {
			return;
		}
		for (final Hotspot hotspot : hotspots) {
			drawHotspot(radius, g2d, hotspot);
		}
	}

	public static void drawPoint(final Graphics2D g, final Point2D.Float point) {
		final int x = (int)Math.round(point.getX());
		final int y = (int)Math.round(point.getY());
		g.drawRect(x - 1, y - 1, 2, 2);
	}

	private static void drawSensor(final int radius, final Graphics2D g2d, final Circle sensor) {
		final double diameter = radius * 2.0;
		final Ellipse2D.Double elips = new Ellipse2D.Double(sensor.getX() - radius, sensor.getY() - radius,
				diameter, diameter);
		g2d.setColor(Color.GRAY);
		g2d.fill(elips);
		g2d.setColor(Color.RED);
		drawPoint(g2d, sensor.getPoint());
		g2d.draw(elips);
	}

	public static void drawSensorNetwork(final Graphics2D g2d, final SensorInfo sensorInfo) {
		if (g2d == null || sensorInfo == null || sensorInfo.parameter == null) {
			return;
		}
		g2d.setPaint(Color.WHITE);
		g2d.fill(new Rectangle2D.Double(0, 0, sensorInfo.parameter.getAreaWidth(),
				sensorInfo.parameter.getAreaHeight()));

		drawSensors(g2d, sensorInfo, null);

		g2d.setColor(Color.BLUE);
		drawHotspots(g2d, sensorInfo.parameter.sensorRadius, sensorInfo.getHotSpots());
	}

	public static void drawSensors(final Graphics2D g2d, final SensorInfo sensorInfo, final Vector<Sensor> sensors) {
		final List<Sensor> tempSensors = (sensors != null) ? sensors : sensorInfo.getSensors();
		if (tempSensors == null) {
			return;
		}
		for (final Circle sensor : tempSensors) {
			drawSensor(sensorInfo.parameter.sensorRadius, g2d, sensor);
		}
	}

	public static BufferedImage getAreaAsImage(final int w, final int h, final JComponent component) {
		final BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		final Graphics2D g2 = image.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
		component.paint(g2);
		g2.dispose();
		return image;
	}
}
