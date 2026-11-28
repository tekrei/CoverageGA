package cga.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Vector;
import javax.swing.JPanel;

import cga.data.Sensor;
import cga.data.SensorInfo;
import cga.utility.SensorDrawUtility;

public class AreaPanel extends JPanel {
	private static final long serialVersionUID = 2L;
	private SensorInfo sensorInfo;

	public AreaPanel() {
		initialize();
	}

	public BufferedImage getAreaAsImage() {
		if (sensorInfo == null || sensorInfo.parameter == null) {
			return null;
		}
		final int w = sensorInfo.parameter.getAreaWidth();
		final int h = sensorInfo.parameter.getAreaHeight();
		return SensorDrawUtility.getAreaAsImage(w, h, this);
	}

	private void initialize() {
		setPreferredSize(new Dimension(400, 400));
		setSize(400, 400);
	}

	public void load() {
		sensorInfo = SensorInfo.getInstance();
		if (sensorInfo.parameter != null) {
			setPreferredSize(new Dimension(sensorInfo.parameter.getAreaWidth(), sensorInfo.parameter.getAreaHeight()));
		}
		revalidate();
		repaint();
	}

	public void loadSensors(final Vector<Sensor> sensors) {
		if (sensorInfo == null) {
			sensorInfo = SensorInfo.getInstance();
		}
		sensorInfo.setSensors(sensors);
		repaint();
	}

	@Override
	protected void paintComponent(final Graphics g) {
		super.paintComponent(g);
		if (sensorInfo != null) {
			SensorDrawUtility.drawSensorNetwork((Graphics2D) g, sensorInfo);
		}
	}
}
