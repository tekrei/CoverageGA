package cga.model;

/**
 * Immutable physical and topological parameters of the sensor network area.
 */
public record ProblemParameters(
		int areaWidth,
		int areaHeight,
		int sensorRadius,
		int kCovered,
		int movementLimit) {

	public ProblemParameters {
		if (areaWidth <= 0 || areaHeight <= 0) {
			throw new IllegalArgumentException("Area dimensions must be positive.");
		}
		if (sensorRadius <= 0) {
			throw new IllegalArgumentException("Sensor radius must be positive.");
		}
		if (kCovered < 0) {
			throw new IllegalArgumentException("kCovered cannot be negative.");
		}
		if (movementLimit < 0) {
			throw new IllegalArgumentException("movementLimit cannot be negative.");
		}
	}

	public int totalArea() {
		return areaWidth * areaHeight;
	}

	public double communicationRange() {
		return sensorRadius * 2.0;
	}

	public ProblemParameters withMovementLimit(final int newMovementLimit) {
		return new ProblemParameters(areaWidth, areaHeight, sensorRadius, kCovered, newMovementLimit);
	}

	public ProblemParameters withKCovered(final int newKCovered) {
		return new ProblemParameters(areaWidth, areaHeight, sensorRadius, newKCovered, movementLimit);
	}

	@Override
	public String toString() {
		return "A(" + areaWidth + "," + areaHeight + ")=" + totalArea()
				+ " kCovered:" + kCovered + " Radius:" + sensorRadius
				+ " movementLimit:" + movementLimit;
	}
}
