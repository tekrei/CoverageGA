package cga.ui;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.List;
import javax.swing.JPanel;

import cga.model.Hotspot;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Canvas panel rendering the sensor field, K-coverage heatmap, communication links, and hotspots.
 */
public class AreaPanel extends JPanel {
	private static final long serialVersionUID = 3L;

	private ProblemParameters parameters;
	private List<Sensor> displayedSensors;
	private List<Hotspot> hotspots;
	private boolean showHeatmap = true;
	private boolean showCommunicationLinks = true;

	public AreaPanel() {
		setPreferredSize(new Dimension(420, 420));
	}

	public void setProblem(final NetworkProblem problem) {
		this.parameters = problem.parameters();
		this.displayedSensors = problem.initialSensors();
		this.hotspots = problem.hotspots();
		setPreferredSize(new Dimension(parameters.areaWidth(), parameters.areaHeight()));
		revalidate();
		repaint();
	}

	public void updateDeployment(final ProblemParameters updatedParams, final List<Sensor> sensors) {
		this.parameters = updatedParams;
		this.displayedSensors = sensors;
		repaint();
	}

	public void setShowHeatmap(final boolean showHeatmap) {
		this.showHeatmap = showHeatmap;
		repaint();
	}

	public void setShowCommunicationLinks(final boolean showCommunicationLinks) {
		this.showCommunicationLinks = showCommunicationLinks;
		repaint();
	}

	public List<Sensor> getDisplayedSensors() {
		return displayedSensors;
	}

	@Override
	protected void paintComponent(final Graphics g) {
		super.paintComponent(g);
		if (parameters != null) {
			SensorDrawUtility.drawSensorNetwork(
					(Graphics2D) g, parameters, displayedSensors, hotspots, showHeatmap, showCommunicationLinks);
		}
	}
}
