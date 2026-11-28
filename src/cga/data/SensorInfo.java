package cga.data;

import java.util.Vector;
import cga.data.ga.GAParameters;

public class SensorInfo {
	private static volatile SensorInfo instance = null;

	public static SensorInfo getInstance() {
		if (instance == null) {
			synchronized (SensorInfo.class) {
				if (instance == null) {
					instance = new SensorInfo();
				}
			}
		}
		return instance;
	}

	public static void load(final Parameter parameter, final Vector<Hotspot> hotspots, final Vector<Sensor> sensors) {
		final SensorInfo info = getInstance();
		info.parameter = parameter;
		info.setHotSpots(hotspots);
		info.setSensors(sensors);
	}

	public boolean saveEliteImage = false;
	public GAParameters gaParameter;
	private Vector<Hotspot> hotspots;
	public Parameter parameter;
	private Vector<Sensor> sensors;

	private SensorInfo() {
		parameter = new Parameter();
		gaParameter = new GAParameters();
		hotspots = new Vector<>();
		sensors = new Vector<>();
	}

	public void addHotspot(final Hotspot hotspot) {
		if (hotspots == null) {
			hotspots = new Vector<>();
		}
		hotspots.add(hotspot);
	}

	public void addSensor(final Sensor sensor) {
		if (sensors == null) {
			sensors = new Vector<>();
		}
		sensors.add(sensor);
	}

	public Vector<Hotspot> getHotSpots() {
		return hotspots;
	}

	public Sensor getSensor(final int i) {
		if (sensors != null && i >= 0 && i < sensors.size()) {
			return sensors.get(i);
		}
		return null;
	}

	public int getSensorCount() {
		return sensors != null ? sensors.size() : 0;
	}

	public Vector<Sensor> getSensors() {
		return sensors;
	}

	public void setHotSpots(final Vector<Hotspot> areaHotSpots) {
		this.hotspots = areaHotSpots != null ? areaHotSpots : new Vector<>();
	}

	public void setSensors(final Vector<Sensor> sensorler) {
		this.sensors = sensorler != null ? sensorler : new Vector<>();
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder(onlyParameters());
		if (sensors != null) {
			for (final Sensor sensor : sensors) {
				sb.append('\n').append(sensor);
			}
		}
		if (hotspots != null) {
			for (final Hotspot hs : hotspots) {
				sb.append('\n').append(hs);
			}
		}
		return sb.toString();
	}

	public String onlyParameters() {
		return parameter + "\n" + gaParameter;
	}

	public void reset() {
		this.parameter = new Parameter();
		this.gaParameter = new GAParameters();
		this.hotspots = new Vector<>();
		this.sensors = new Vector<>();
		this.saveEliteImage = false;
	}
}
