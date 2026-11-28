package cga.model;

/**
 * Immutable target hotspot point that requires k-coverage.
 */
public record Hotspot(int id, float x, float y) {
	public double distanceSqTo(final Sensor sensor) {
		final double dx = this.x - sensor.x();
		final double dy = this.y - sensor.y();
		return dx * dx + dy * dy;
	}

	@Override
	public String toString() {
		return "Hotspot id:" + id + " x:" + x + " y:" + y;
	}
}
