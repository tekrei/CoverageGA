package cga.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.List;
import javax.swing.JComponent;

import cga.engine.GridCoverageCalculator;
import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Swing/Graphics2D rendering helpers supporting K-coverage heatmaps and communication graph links.
 */
public final class SensorDrawUtility {
	private static final Color[] HEATMAP_PALETTE = {
			new Color(224, 242, 254), // 1-covered: light sky blue
			new Color(125, 211, 252), // 2-covered: medium sky blue
			new Color(56, 189, 248),  // 3-covered: vibrant cyan-blue
			new Color(2, 132, 199),   // 4-covered: deep blue
			new Color(3, 105, 161)    // 5+-covered: dark navy blue
	};

	private SensorDrawUtility() {
	}

	public static void drawSensorNetwork(
			final Graphics2D g2d,
			final ProblemParameters params,
			final List<Sensor> sensors,
			final List<Hotspot> hotspots,
			final boolean showHeatmap,
			final boolean showCommunicationLinks) {
		if (g2d == null || params == null) {
			return;
		}
		final int width = params.areaWidth();
		final int height = params.areaHeight();
		final int defaultRadius = params.sensorRadius();

		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setPaint(Color.WHITE);
		g2d.fill(new Rectangle2D.Double(0, 0, width, height));

		if (sensors != null && !sensors.isEmpty()) {
			if (showHeatmap) {
				drawHeatmapLayer(g2d, sensors, params);
			}

			for (final Sensor sensor : sensors) {
				final int r = sensor.effectiveRadius(defaultRadius);
				final double diameter = r * 2.0;
				final Ellipse2D.Double circle = new Ellipse2D.Double(
						sensor.x() - r, sensor.y() - r, diameter, diameter);
				if (!showHeatmap) {
					g2d.setColor(new Color(180, 180, 180, 140));
					g2d.fill(circle);
				}
				g2d.setColor(new Color(220, 38, 38, 190));
				g2d.draw(circle);
				drawPoint(g2d, sensor.x(), sensor.y());
			}

			if (showCommunicationLinks) {
				drawCommunicationLinks(g2d, sensors, defaultRadius);
			}
		}

		if (hotspots != null) {
			final double diameter = defaultRadius * 2.0;
			g2d.setColor(new Color(37, 99, 235));
			for (final Hotspot hotspot : hotspots) {
				final Ellipse2D.Double circle = new Ellipse2D.Double(
						hotspot.x() - defaultRadius, hotspot.y() - defaultRadius, diameter, diameter);
				g2d.draw(circle);
				drawPoint(g2d, hotspot.x(), hotspot.y());
			}
		}
	}

	private static void drawHeatmapLayer(
			final Graphics2D g2d,
			final List<Sensor> sensors,
			final ProblemParameters params) {
		final int w = params.areaWidth();
		final int h = params.areaHeight();
		final GridCoverageCalculator calc = new GridCoverageCalculator(false);
		final int[] depthGrid = calc.computeCoverageDepthGrid(sensors, params);

		final BufferedImage heatmapImg = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		if (heatmapImg.getRaster().getDataBuffer() instanceof DataBufferInt dataBuffer) {
			final int[] pixels = dataBuffer.getData();
			final int whiteRgb = Color.WHITE.getRGB();

			for (int i = 0; i < depthGrid.length; i++) {
				final int depth = depthGrid[i];
				if (depth <= 0) {
					pixels[i] = whiteRgb;
				} else {
					final int idx = Math.min(depth - 1, HEATMAP_PALETTE.length - 1);
					pixels[i] = HEATMAP_PALETTE[idx].getRGB();
				}
			}
		}
		g2d.drawImage(heatmapImg, 0, 0, null);
	}

	private static void drawCommunicationLinks(
			final Graphics2D g2d,
			final List<Sensor> sensors,
			final int defaultRadius) {
		final Stroke oldStroke = g2d.getStroke();
		g2d.setColor(new Color(22, 163, 74, 210));
		g2d.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1.0f,
				new float[] { 4f, 4f }, 0f));

		final int n = sensors.size();
		for (int i = 0; i < n; i++) {
			final Sensor s1 = sensors.get(i);
			for (int j = i + 1; j < n; j++) {
				final Sensor s2 = sensors.get(j);
				if (s1.isConnectedTo(s2, defaultRadius)) {
					g2d.draw(new Line2D.Float(s1.x(), s1.y(), s2.x(), s2.y()));
				}
			}
		}
		g2d.setStroke(oldStroke);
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
