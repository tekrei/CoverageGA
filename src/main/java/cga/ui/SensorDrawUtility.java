package cga.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JComponent;

import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Swing/Graphics2D rendering helpers for visualizing sensor networks and hotspots.
 */
public final class SensorDrawUtility {
	private SensorDrawUtility() {
	}

	public static void drawSensorNetwork(
			final Graphics2D g2d,
			final ProblemParameters params,
			final List<Sensor> sensors,
			final List<Hotspot> hotspots) {
		if (g2d == null || params == null) {
			return;
		}
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setPaint(Color.WHITE);
		g2d.fill(new Rectangle2D.Double(0, 0, params.areaWidth(), params.areaHeight()));

		final int radius = params.sensorRadius();
		final double diameter = radius * 2.0;

		if (sensors != null) {
			for (final Sensor sensor : sensors) {
				final Ellipse2D.Double circle = new Ellipse2D.Double(
						sensor.x() - radius, sensor.y() - radius, diameter, diameter);
				g2d.setColor(new Color(180, 180, 180, 180));
				g2d.fill(circle);
				g2d.setColor(Color.RED);
				g2d.draw(circle);
				drawPoint(g2d, sensor.x(), sensor.y());
			}
		}

		if (hotspots != null) {
			g2d.setColor(Color.BLUE);
			for (final Hotspot hotspot : hotspots) {
				final Ellipse2D.Double circle = new Ellipse2D.Double(
						hotspot.x() - radius, hotspot.y() - radius, diameter, diameter);
				g2d.draw(circle);
				drawPoint(g2d, hotspot.x(), hotspot.y());
			}
		}
	}

	public static void drawPoint(final Graphics2D g, final float x, final float y) {
		final int rx = Math.round(x);
		final int ry = Math.round(y);
		g.drawRect(rx - 1, ry - 1, 2, 2);
	}

	public static BufferedImage renderToImage(final int width, final int height, final JComponent component) {
		final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		final Graphics2D g2 = image.createGraphics();
		component.paint(g2);
		g2.dispose();
		return image;
	}
}
