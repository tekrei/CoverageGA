package cga.utility;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Vector;

import cga.data.Circle;
import cga.data.Hotspot;
import cga.data.Sensor;
import cga.data.SensorInfo;
import cga.data.ga.Movement;

public class GeneticAlgorithmUtility {
	private static volatile GeneticAlgorithmUtility instance = null;
	private static final int INVALID_COVERAGE_PENALTY = -100_000_000;

	public static GeneticAlgorithmUtility getInstance() {
		if (instance == null) {
			synchronized (GeneticAlgorithmUtility.class) {
				if (instance == null) {
					instance = new GeneticAlgorithmUtility();
				}
			}
		}
		return instance;
	}

	private Graphics2D g2d;
	private BufferedImage image;

	private GeneticAlgorithmUtility() {
	}

	public Sensor applyMovement(final Sensor sensor, final Movement mi) {
		return new Sensor(sensor.getId(), sensor.getX() + mi.getXInc(), sensor.getY() + mi.getYInc());
	}

	public void applyMovement(final Vector<Sensor> sensors, final Movement[] movement) {
		for (int i = 0; i < sensors.size(); i++) {
			sensors.set(i, applyMovement(sensors.get(i), movement[i]));
		}
	}

	public int calculateArea(final Vector<Sensor> sensors, final SensorInfo sensorInfo, final String fileNamePrefix,
			final boolean saveImage) {
		if (g2d == null || image == null
				|| image.getWidth() != sensorInfo.parameter.getAreaWidth()
				|| image.getHeight() != sensorInfo.parameter.getAreaHeight()) {
			initImage(null);
		}
		g2d.setPaint(Color.WHITE);
		g2d.fill(new Rectangle2D.Double(0, 0, sensorInfo.parameter.getAreaWidth(),
				sensorInfo.parameter.getAreaHeight()));
		SensorDrawUtility.drawSensors(g2d, sensorInfo, sensors);
		g2d.setColor(Color.BLUE);
		SensorDrawUtility.drawHotspots(g2d, sensorInfo.parameter.sensorRadius, sensorInfo.getHotSpots());
		return SensorUtility.calculateArea(image, fileNamePrefix, saveImage);
	}

	public int calculateFitness(final Vector<Sensor> sensors, final SensorInfo sensorInfo) {
		if (!isKCovered(sensors, sensorInfo)) {
			return INVALID_COVERAGE_PENALTY;
		}
		final int connectedComponentCount = countConnectedComponents(sensors);
		if (connectedComponentCount > 1) {
			final int distanceBetweenConComps = distanceBetweenConnectedComponents(connectedComponentCount, sensors);
			return -(distanceBetweenConComps * connectedComponentCount);
		}
		return calculateArea(sensors, sensorInfo, null, false);
	}

	protected int distanceBetweenConnectedComponents(final int connectedComponentCount, final Vector<Sensor> sensors) {
		@SuppressWarnings("unchecked")
		final List<Sensor>[] connectedComponents = new ArrayList[connectedComponentCount];
		for (int i = 0; i < connectedComponentCount; i++) {
			connectedComponents[i] = new ArrayList<>();
		}
		for (final Sensor sensor : sensors) {
			final int idx = sensor.getConnectedComponentNumber() - 1;
			if (idx >= 0 && idx < connectedComponentCount) {
				connectedComponents[idx].add(sensor);
			}
		}
		int totalDistance = 0;
		for (int i = 0; i < connectedComponents.length; i++) {
			for (int j = i + 1; j < connectedComponents.length; j++) {
				totalDistance += distanceBetween(connectedComponents[i], connectedComponents[j]);
			}
		}
		return totalDistance;
	}

	private int countConnectedComponents(final Vector<Sensor> sensors) {
		createNeighbourhood(sensors);
		int groupNumber = 0;
		for (final Sensor sensor : sensors) {
			if (sensor.getStatus() == Sensor.WHITE) {
				bfs(sensor, ++groupNumber);
			}
		}
		return groupNumber;
	}

	private void createNeighbourhood(final Vector<Sensor> sensors) {
		final int size = sensors.size();
		for (final Sensor sensor : sensors) {
			sensor.clearNeighbours();
			sensor.setStatus(Sensor.WHITE);
		}
		for (int i = 0; i < size; i++) {
			final Sensor s1 = sensors.get(i);
			for (int j = i + 1; j < size; j++) {
				final Sensor s2 = sensors.get(j);
				if (s1.connectedTo(s2)) {
					s1.addNeighbour(s2);
					s2.addNeighbour(s1);
				}
			}
		}
	}

	private void bfs(final Sensor startSensor, final int connectedComponentGroup) {
		final Deque<Sensor> queue = new ArrayDeque<>();
		startSensor.setStatus(Sensor.BLACK);
		startSensor.setConnectedComponentNumber(connectedComponentGroup);
		queue.add(startSensor);

		while (!queue.isEmpty()) {
			final Sensor current = queue.poll();
			if (current.getNeighbours() != null) {
				for (final Sensor neighbour : current.getNeighbours()) {
					if (neighbour.getStatus() == Sensor.WHITE) {
						neighbour.setStatus(Sensor.BLACK);
						neighbour.setConnectedComponentNumber(connectedComponentGroup);
						queue.add(neighbour);
					}
				}
			}
		}
	}

	private int distanceBetween(final List<Sensor> group1, final List<Sensor> group2) {
		double minSq = Double.MAX_VALUE;
		for (final Circle group1Sensor : group1) {
			for (final Circle group2Sensor : group2) {
				final double distSq = group1Sensor.getPoint().distanceSq(group2Sensor.getPoint());
				if (distSq < minSq) {
					minSq = distSq;
				}
			}
		}
		return (minSq == Double.MAX_VALUE) ? 0 : (int) Math.sqrt(minSq);
	}

	public void initImage(final Graphics2D externalG2d) {
		if (externalG2d == null) {
			final int width = Math.max(1, SensorInfo.getInstance().parameter.getAreaWidth());
			final int height = Math.max(1, SensorInfo.getInstance().parameter.getAreaHeight());
			image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
			g2d = image.createGraphics();
		} else {
			g2d = externalG2d;
		}
	}

	protected boolean isConnected(final Vector<Sensor> sensors) {
		if (sensors == null || sensors.isEmpty()) {
			return true;
		}
		return countConnectedComponents(sensors) == 1;
	}

	private boolean isKCovered(final Vector<Sensor> sensors, final SensorInfo sensorInfo) {
		final int kCovered = sensorInfo.parameter.kCovered;
		final double radiusSq = Math.pow(sensorInfo.parameter.sensorRadius, 2);

		for (final Hotspot hotSpot : sensorInfo.getHotSpots()) {
			int covered = 0;
			for (final Sensor sensor : sensors) {
				if (hotSpot.getPoint().distanceSq(sensor.getPoint()) <= radiusSq) {
					covered++;
					if (covered >= kCovered) {
						break;
					}
				}
			}
			if (covered < kCovered) {
				return false;
			}
		}
		return true;
	}

	protected void setImage(final Graphics2D externalG2d) {
		g2d = externalG2d;
	}
}
