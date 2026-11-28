package cga.data;

import java.util.ArrayList;
import java.util.List;

public class Sensor extends Circle {
	public static final int BLACK = 1;
	public static final int GRAY = 2;
	public static final int WHITE = 0;

	private int connectedComponentNumber;
	private List<Sensor> neighbours;
	private int status = WHITE;

	public Sensor(final int id, final float x, final float y) {
		super(id, x, y);
	}

	public void addNeighbour(final Sensor neighbour) {
		if (neighbours == null) {
			neighbours = new ArrayList<>();
		}
		neighbours.add(neighbour);
	}

	public void clearNeighbours() {
		if (neighbours != null) {
			neighbours.clear();
		}
	}

	public boolean connectedTo(final Circle sensor) {
		final double diameter = SensorInfo.getInstance().parameter.sensorRadius * 2.0;
		return getPoint().distanceSq(sensor.getPoint()) <= diameter * diameter;
	}

	public int getConnectedComponentNumber() {
		return connectedComponentNumber;
	}

	public List<Sensor> getNeighbours() {
		return neighbours;
	}

	public int getStatus() {
		return status;
	}

	public void setConnectedComponentNumber(final int connectionSetNumber) {
		this.connectedComponentNumber = connectionSetNumber;
	}

	public void setStatus(final int status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "Sensor " + super.toString();
	}
}
