package cga.model;

/**
 * Immutable movement offset (dx, dy) applied to a sensor node.
 */
public record Movement(int dx, int dy) {
	public static final Movement ZERO = new Movement(0, 0);

	@Override
	public String toString() {
		return dx + " " + dy;
	}
}
