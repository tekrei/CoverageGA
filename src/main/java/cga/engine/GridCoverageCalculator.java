package cga.engine;

import java.util.List;
import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Headless, AWT-free, thread-safe coverage calculator supporting heterogeneous sensor radii
 * and K-coverage depth grid computation for UI heatmaps.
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
		final int defaultRadius = parameters.sensorRadius();

		final boolean[] covered = new boolean[width * height];
		int count = 0;

		for (final Sensor sensor : sensors) {
			final int r = sensor.effectiveRadius(defaultRadius);
			count += markCircle(covered, width, height, sensor.x(), sensor.y(), r);
		}

		if (includeHotspotCircles && hotspots != null) {
			for (final Hotspot hotspot : hotspots) {
				count += markCircle(covered, width, height, hotspot.x(), hotspot.y(), defaultRadius);
			}
		}

		return count;
	}

	@Override
	public int[] computeCoverageDepthGrid(
			final List<Sensor> sensors,
			final ProblemParameters parameters) {
		final int width = parameters.areaWidth();
		final int height = parameters.areaHeight();
		final int defaultRadius = parameters.sensorRadius();
		final int[] depthGrid = new int[width * height];

		for (final Sensor sensor : sensors) {
			final int r = sensor.effectiveRadius(defaultRadius);
			final double rSq = (double) r * r;
			final int minX = Math.max(0, (int) Math.floor(sensor.x() - r));
			final int maxX = Math.min(width - 1, (int) Math.ceil(sensor.x() + r));
			final int minY = Math.max(0, (int) Math.floor(sensor.y() - r));
			final int maxY = Math.min(height - 1, (int) Math.ceil(sensor.y() + r));

			for (int y = minY; y <= maxY; y++) {
				final double dy = y - sensor.y();
				final double dySq = dy * dy;
				final int rowOffset = y * width;
				for (int x = minX; x <= maxX; x++) {
					final double dx = x - sensor.x();
					if (dx * dx + dySq <= rSq) {
						depthGrid[rowOffset + x]++;
					}
				}
			}
		}
		return depthGrid;
	}

	private int markCircle(
			final boolean[] covered,
			final int width,
			final int height,
			final float cx,
			final float cy,
			final int radius) {
		final double radiusSq = (double) radius * radius;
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
