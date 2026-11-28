package cga;

import java.awt.BorderLayout;
import java.util.List;
import java.util.Vector;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import cga.data.Sensor;
import cga.ga.GANotifier;
import cga.ga.GeneticAlgorithm;
import cga.ui.AreaPanel;
import cga.ui.ParameterPanel;
import cga.utility.SensorUtility;

public class CoverageFrame extends JFrame implements GANotifier {
	private static final long serialVersionUID = 2L;

	private AreaPanel pnlArea;
	private ParameterPanel pnlParameter;

	public static void main(final String[] args) {
		SwingUtilities.invokeLater(CoverageFrame::new);
	}

	public CoverageFrame() {
		initialize();
	}

	public void calculateArea() {
		final int area = SensorUtility.calculateArea(pnlArea.getAreaAsImage(), null, false);
		JOptionPane.showMessageDialog(this, "Total Covered Area: " + area + " px", "Coverage Result",
				JOptionPane.INFORMATION_MESSAGE);
	}

	private AreaPanel createPnlArea() {
		if (pnlArea == null) {
			pnlArea = new AreaPanel();
		}
		return pnlArea;
	}

	private ParameterPanel createPnlParameter() {
		if (pnlParameter == null) {
			pnlParameter = new ParameterPanel(this);
		}
		return pnlParameter;
	}

	@Override
	public void finished() {
		SwingUtilities.invokeLater(() -> pnlParameter.enableRunButton());
	}

	private void initialize() {
		setTitle("CoverageGA - K-Covered & Connected Sensor Network Optimizer");
		setSize(640, 460);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

		final JSplitPane jsp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, createPnlParameter(), createPnlArea());
		jsp.setDividerSize(2);
		jsp.setDividerLocation(215);

		setLayout(new BorderLayout());
		setContentPane(jsp);
		setVisible(true);
	}

	public void load() {
		pnlArea.load();
	}

	public void loadSensors(final Vector<Sensor> sensors) {
		pnlArea.loadSensors(sensors);
	}

	public void loadSensors(final List<Sensor> sensors) {
		pnlArea.loadSensors(new Vector<>(sensors));
	}

	@Override
	public void notify(final String message) {
		SwingUtilities.invokeLater(() -> {
			pnlParameter.info(message);
			pnlArea.repaint();
		});
	}

	private void runGA() {
		new GeneticAlgorithm(this).runGA();
	}

	public void startGAThread() {
		final Thread gaThread = new Thread(this::runGA, "GA-Worker-Thread");
		gaThread.setDaemon(true);
		gaThread.start();
	}
}
