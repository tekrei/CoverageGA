package cga.ui;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import cga.model.Hotspot;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Interactive canvas panel rendering the sensor field, K-coverage heatmap, communication links,
 * and hotspots. Supports adding, dragging, and right-click deleting sensors and hotspots.
 */
public class AreaPanel extends JPanel {
	private static final long serialVersionUID = 4L;
	private static final double PICK_RADIUS_SQ = 12.0 * 12.0;

	public enum EditMode {
		VIEW_DRAG,
		ADD_SENSOR,
		ADD_HOTSPOT
	}

	public interface TopologyChangeListener {
		void onTopologyChanged(NetworkProblem updatedProblem);
	}

	private ProblemParameters parameters;
	private List<Sensor> displayedSensors = new ArrayList<>();
	private List<Hotspot> hotspots = new ArrayList<>();
	private boolean showHeatmap = true;
	private boolean showCommunicationLinks = true;
	private EditMode editMode = EditMode.VIEW_DRAG;
	private TopologyChangeListener topologyChangeListener;

	private int draggedSensorIdx = -1;
	private int draggedHotspotIdx = -1;

	public AreaPanel() {
		setPreferredSize(new Dimension(420, 420));
		setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
		installMouseHandlers();
	}

	public void setTopologyChangeListener(final TopologyChangeListener listener) {
		this.topologyChangeListener = listener;
	}

	public void setEditMode(final EditMode editMode) {
		this.editMode = editMode;
	}

	public void setProblem(final NetworkProblem problem) {
		this.parameters = problem.parameters();
		this.displayedSensors = new ArrayList<>(problem.initialSensors());
		this.hotspots = new ArrayList<>(problem.hotspots());
		setPreferredSize(new Dimension(parameters.areaWidth(), parameters.areaHeight()));
		revalidate();
		repaint();
	}

	public void updateDeployment(final ProblemParameters updatedParams, final List<Sensor> sensors) {
		this.parameters = updatedParams;
		this.displayedSensors = new ArrayList<>(sensors);
		repaint();
	}

	public void updateParametersOnly(final ProblemParameters updatedParams) {
		this.parameters = updatedParams;
		setPreferredSize(new Dimension(parameters.areaWidth(), parameters.areaHeight()));
		revalidate();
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
		return List.copyOf(displayedSensors);
	}

	public List<Hotspot> getHotspots() {
		return List.copyOf(hotspots);
	}

	public NetworkProblem toCurrentProblem(final ProblemParameters activeParams) {
		this.parameters = activeParams;
		return new NetworkProblem(activeParams, rebuildSensorIds(displayedSensors), rebuildHotspotIds(hotspots));
	}

	private void installMouseHandlers() {
		final MouseAdapter adapter = new MouseAdapter() {
			@Override
			public void mousePressed(final MouseEvent e) {
				if (parameters == null) {
					parameters = new ProblemParameters(400, 400, 50, 1, 3, true);
				}
				final int x = clampX(e.getX());
				final int y = clampY(e.getY());

				if (SwingUtilities.isRightMouseButton(e)) {
					handleDeleteAt(x, y);
					return;
				}

				if (!SwingUtilities.isLeftMouseButton(e)) {
					return;
				}

				final int hitSensor = findNearestSensorIndex(x, y);
				final int hitHotspot = findNearestHotspotIndex(x, y);

				if (editMode == EditMode.ADD_SENSOR && hitSensor == -1) {
					displayedSensors.add(new Sensor(displayedSensors.size(), x, y));
					notifyTopologyUpdated();
					return;
				}
				if (editMode == EditMode.ADD_HOTSPOT && hitHotspot == -1) {
					hotspots.add(new Hotspot(hotspots.size(), x, y));
					notifyTopologyUpdated();
					return;
				}

				if (hitSensor != -1) {
					draggedSensorIdx = hitSensor;
				} else if (hitHotspot != -1) {
					draggedHotspotIdx = hitHotspot;
				} else if (editMode == EditMode.ADD_SENSOR) {
					displayedSensors.add(new Sensor(displayedSensors.size(), x, y));
					notifyTopologyUpdated();
				} else if (editMode == EditMode.ADD_HOTSPOT) {
					hotspots.add(new Hotspot(hotspots.size(), x, y));
					notifyTopologyUpdated();
				}
			}

			@Override
			public void mouseDragged(final MouseEvent e) {
				if (parameters == null) {
					return;
				}
				final int x = clampX(e.getX());
				final int y = clampY(e.getY());

				if (draggedSensorIdx >= 0 && draggedSensorIdx < displayedSensors.size()) {
					final Sensor old = displayedSensors.get(draggedSensorIdx);
					displayedSensors.set(draggedSensorIdx, new Sensor(old.id(), x, y, old.radius()));
					repaint();
				} else if (draggedHotspotIdx >= 0 && draggedHotspotIdx < hotspots.size()) {
					final Hotspot old = hotspots.get(draggedHotspotIdx);
					hotspots.set(draggedHotspotIdx, new Hotspot(old.id(), x, y));
					repaint();
				}
			}

			@Override
			public void mouseReleased(final MouseEvent e) {
				if (draggedSensorIdx >= 0 || draggedHotspotIdx >= 0) {
					draggedSensorIdx = -1;
					draggedHotspotIdx = -1;
					notifyTopologyUpdated();
				}
			}
		};

		addMouseListener(adapter);
		addMouseMotionListener(adapter);
	}

	private void handleDeleteAt(final int x, final int y) {
		final int hitSensor = findNearestSensorIndex(x, y);
		if (hitSensor != -1 && displayedSensors.size() > 1) {
			displayedSensors.remove(hitSensor);
			displayedSensors = new ArrayList<>(rebuildSensorIds(displayedSensors));
			notifyTopologyUpdated();
			return;
		}
		final int hitHotspot = findNearestHotspotIndex(x, y);
		if (hitHotspot != -1) {
			hotspots.remove(hitHotspot);
			hotspots = new ArrayList<>(rebuildHotspotIds(hotspots));
			notifyTopologyUpdated();
		}
	}

	private void notifyTopologyUpdated() {
		repaint();
		if (topologyChangeListener != null && parameters != null) {
			topologyChangeListener.onTopologyChanged(toCurrentProblem(parameters));
		}
	}

	private int findNearestSensorIndex(final int x, final int y) {
		int bestIdx = -1;
		double bestDistSq = PICK_RADIUS_SQ;
		for (int i = 0; i < displayedSensors.size(); i++) {
			final Sensor s = displayedSensors.get(i);
			final double dx = s.x() - x;
			final double dy = s.y() - y;
			final double dSq = dx * dx + dy * dy;
			if (dSq <= bestDistSq) {
				bestDistSq = dSq;
				bestIdx = i;
			}
		}
		return bestIdx;
	}

	private int findNearestHotspotIndex(final int x, final int y) {
		int bestIdx = -1;
		double bestDistSq = PICK_RADIUS_SQ;
		for (int i = 0; i < hotspots.size(); i++) {
			final Hotspot h = hotspots.get(i);
			final double dx = h.x() - x;
			final double dy = h.y() - y;
			final double dSq = dx * dx + dy * dy;
			if (dSq <= bestDistSq) {
				bestDistSq = dSq;
				bestIdx = i;
			}
		}
		return bestIdx;
	}

	private int clampX(final int x) {
		return Math.max(0, Math.min(parameters.areaWidth(), x));
	}

	private int clampY(final int y) {
		return Math.max(0, Math.min(parameters.areaHeight(), y));
	}

	private static List<Sensor> rebuildSensorIds(final List<Sensor> list) {
		final List<Sensor> rebuilt = new ArrayList<>(list.size());
		for (int i = 0; i < list.size(); i++) {
			final Sensor s = list.get(i);
			rebuilt.add(new Sensor(i, s.x(), s.y(), s.radius()));
		}
		return rebuilt;
	}

	private static List<Hotspot> rebuildHotspotIds(final List<Hotspot> list) {
		final List<Hotspot> rebuilt = new ArrayList<>(list.size());
		for (int i = 0; i < list.size(); i++) {
			final Hotspot h = list.get(i);
			rebuilt.add(new Hotspot(i, h.x(), h.y()));
		}
		return rebuilt;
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
