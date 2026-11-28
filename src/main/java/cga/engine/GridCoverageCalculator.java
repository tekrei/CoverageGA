package cga.engine;

import java.util.List;
import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Headless, AWT-free, thread-safe coverage calculator using fast bounding-box grid rasterization.
 * Eliminates Graphics2D overhead and enables parallel fitness evaluation across all CPU cores.
 */
public class GridCoverageCalculator implements CoverageCalculator {
	private final boolean includeHotspotCircles;

	public GridCoverageCalculator() {
		this(false);
	}

	public GridCoverageCalculator(final boolean includeHotspotCircles) {
		this.includeHotspotCircles = includeHotspotCircles;
	}

	@Override
	public int calculateCoveredArea(
			final List<Sensor> sensors,
			final List<Hotspot> hotspots,
			final ProblemParameters parameters) {
		final int width = parameters.areaWidth();
		final int height = parameters.areaHeight();
		final int r = parameters.sensorRadius();
		final double rSq = (double) r * r;

		final boolean[] covered = new boolean[width * height];
		int count = 0;

		for (final Sensor sensor : sensors) {
			count += markCircle(covered, width, height, sensor.x(), sensor.y(), r, rSq);
		}

		if (includeHotspotCircles && hotspots != null) {
			for (final Hotspot hotspot : hotspots) {
				count += markCircle(covered, width, height, hotspot.x(), hotspot.y(), r, rSq);
			}
		}

		return count;
	}

	private int markCircle(
			final boolean[] covered,
			final int width,
			final int height,
			final float cx,
			final float cy,
			final int radius,
			final double radiusSq) {
		final int minX = Math.max(0, (int) Math.floor(cx - radius));
		final int maxX = Math.min(width - 1, (int) Math.ceil(cx + radius));
		final int minY = Math.max(0, (int) Math.floor(cy - radius));
		final int maxY = Math.min(height - 1, (int) Math.ceil(cy + radius));

		int newlyCovered = 0;
		for (int y = minY; y <= maxY; y++) {
			final double dy = y - cy;
			final double dySq = dy * dy;
			final int rowOffset = y * width;
			for (int x = minX; x <= maxX; x++) {
				final int idx = rowOffset + x;
				if (!covered[idx]) {
					final double dx = x - cx;
					if (dx * dx + dySq <= radiusSq) {
						covered[idx] = true;
						newlyCovered++;
					}
				}
			}
		}
		return newlyCovered;
	}
}
