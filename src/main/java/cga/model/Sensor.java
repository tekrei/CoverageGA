package cga.model;

/**
 * Immutable sensor node position with optional per-sensor sensing radius (heterogeneous WSN support).
 * A radius <= 0 indicates that the network's default sensor radius should be used.
 */
public record Sensor(int id, float x, float y, int radius) {
	public Sensor(final int id, final float x, final float y) {
		this(id, x, y, -1);
	}

	public int effectiveRadius(final int defaultRadius) {
		return radius > 0 ? radius : defaultRadius;
	}

	public double communicationRange(final int defaultRadius) {
		return effectiveRadius(defaultRadius) * 2.0;
	}

	public Sensor moveClamped(final Movement movement, final int maxWidth, final int maxHeight) {
		final float nx = Math.max(0f, Math.min(maxWidth, this.x + movement.dx()));
		final float ny = Math.max(0f, Math.min(maxHeight, this.y + movement.dy()));
		return new Sensor(this.id, nx, ny, this.radius);
	}

	public Sensor move(final Movement movement) {
		return new Sensor(this.id, this.x + movement.dx(), this.y + movement.dy(), this.radius);
	}

	public double distanceSqTo(final Sensor other) {
		final double dx = this.x - other.x();
		final double dy = this.y - other.y();
		return dx * dx + dy * dy;
	}

	public double distanceTo(final Sensor other) {
		return Math.sqrt(distanceSqTo(other));
	}

	public boolean isConnectedTo(final Sensor other, final int defaultRadius) {
		// Symmetric link check: both nodes must be within the minimum communication range
		final double r1 = this.communicationRange(defaultRadius);
		final double r2 = other.communicationRange(defaultRadius);
		final double linkRange = Math.min(r1, r2);
		return distanceSqTo(other) <= linkRange * linkRange;
	}

	@Override
	public String toString() {
		return "Sensor id:" + id + " x:" + x + " y:" + y + (radius > 0 ? " r:" + radius : "");
	}
}
