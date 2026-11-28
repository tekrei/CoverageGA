package cga.model;

/**
 * Immutable sensor node position.
 */
public record Sensor(int id, float x, float y) {
	public Sensor move(final Movement movement) {
		return new Sensor(this.id, this.x + movement.dx(), this.y + movement.dy());
	}

	public double distanceSqTo(final Sensor other) {
		final double dx = this.x - other.x();
		final double dy = this.y - other.y();
		return dx * dx + dy * dy;
	}

	public double distanceTo(final Sensor other) {
		return Math.sqrt(distanceSqTo(other));
	}

	public boolean isConnectedTo(final Sensor other, final double communicationRange) {
		return distanceSqTo(other) <= communicationRange * communicationRange;
	}

	@Override
	public String toString() {
		return "Sensor id:" + id + " x:" + x + " y:" + y;
	}
}
