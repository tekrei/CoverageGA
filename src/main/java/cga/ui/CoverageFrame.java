package cga.ui;

import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import cga.engine.GANotifier;
import cga.engine.GeneticAlgorithm;
import cga.engine.GridCoverageCalculator;
import cga.io.ResultExporter;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;

/**
 * Main Swing desktop window for CoverageGA 3.0.0.
 */
public class CoverageFrame extends JFrame {
	private static final long serialVersionUID = 3L;

	private AreaPanel pnlArea;
	private ParameterPanel pnlParameter;
	private NetworkProblem currentProblem;
	private GenerationResult lastResult;

	public static void main(final String[] args) {
		SwingUtilities.invokeLater(CoverageFrame::new);
	}

	public CoverageFrame() {
		initialize();
	}

	private void initialize() {
		setTitle("CoverageGA 3.0.0 - K-Covered & Connected Sensor Network Optimizer");
		setSize(680, 500);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

		pnlParameter = new ParameterPanel(this);
		pnlArea = new AreaPanel();

		final JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlParameter, pnlArea);
		splitPane.setDividerSize(2);
		splitPane.setDividerLocation(240);

		setLayout(new BorderLayout());
		setContentPane(splitPane);
		setVisible(true);
	}

	public void setProblem(final NetworkProblem problem) {
		this.currentProblem = problem;
		this.lastResult = null;
		pnlArea.setProblem(problem);
	}

	public void calculateCurrentArea() {
		if (currentProblem == null || pnlArea.getDisplayedSensors() == null) {
			JOptionPane.showMessageDialog(this, "Please load a sensor XML file first.", "No Problem Loaded",
					JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			final ProblemParameters params = pnlParameter.readProblemParameters();
			final GridCoverageCalculator calc = new GridCoverageCalculator(false);
			final int area = calc.calculateCoveredArea(
					pnlArea.getDisplayedSensors(), currentProblem.hotspots(), params);
			JOptionPane.showMessageDialog(this, "Total Covered Area: " + area + " px", "Coverage Result",
					JOptionPane.INFORMATION_MESSAGE);
		} catch (final IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, "Invalid parameter: " + ex.getMessage(), "Input Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void startOptimization(
			final ProblemParameters updatedParams,
			final GAParameters gaParams,
			final boolean saveEliteSnapshots) {
		if (currentProblem == null) {
			JOptionPane.showMessageDialog(this, "Please load a sensor XML file first.", "No Problem Loaded",
					JOptionPane.WARNING_MESSAGE);
			pnlParameter.onOptimizationFinished(false);
			return;
		}

		final NetworkProblem runProblem = currentProblem.withParameters(updatedParams);
		this.currentProblem = runProblem;

		final GeneticAlgorithm ga = new GeneticAlgorithm(runProblem, gaParams);
		ga.setNotifier(new GANotifier() {
			@Override
			public void onGenerationImproved(final GenerationResult result) {
				SwingUtilities.invokeLater(() -> {
					pnlArea.updateDeployment(updatedParams, result.deployedSensors());
					if (saveEliteSnapshots) {
						saveSnapshot(updatedParams, result);
					}
				});
			}

			@Override
			public void onMessage(final String message) {
				SwingUtilities.invokeLater(() -> pnlParameter.appendInfo(message));
			}

			@Override
			public void onFinished(final GenerationResult finalResult) {
				SwingUtilities.invokeLater(() -> {
					lastResult = finalResult;
					pnlArea.updateDeployment(updatedParams, finalResult.deployedSensors());
					pnlParameter.onOptimizationFinished(true);
				});
			}
		});

		final Thread worker = new Thread(ga::run, "CoverageGA-Engine-Thread");
		worker.setDaemon(true);
		worker.start();
	}

	private void saveSnapshot(final ProblemParameters params, final GenerationResult result) {
		try {
			final BufferedImage img = SensorDrawUtility.renderToImage(
					params.areaWidth(), params.areaHeight(), pnlArea);
			final String name = "elite_" + result.generation() + "_" + result.bestChromosome().fitness() + ".jpg";
			ImageIO.write(img, "jpg", new File(name));
		} catch (final Exception ignored) {
		}
	}

	public void exportLastResult() {
		if (lastResult == null) {
			return;
		}
		final JFileChooser chooser = new JFileChooser(new File("."));
		chooser.setDialogTitle("Select Output Base Name");
		if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
			final File selected = chooser.getSelectedFile();
			final String base = selected.getAbsolutePath().replaceFirst("\\.(json|csv)$", "");
			try {
				final File jsonFile = new File(base + ".json");
				final File csvFile = new File(base + ".csv");
				ResultExporter.exportSummaryToJson(jsonFile, lastResult);
				ResultExporter.exportSensorsToCsv(csvFile, lastResult);
				pnlParameter.appendInfo("Exported: " + jsonFile.getName() + " & " + csvFile.getName());
			} catch (final Exception ex) {
				JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Export Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}
}
