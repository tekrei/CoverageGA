package cga.ui;

import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import cga.engine.FitnessEvaluator;
import cga.engine.GANotifier;
import cga.engine.GeneticAlgorithm;
import cga.engine.GridCoverageCalculator;
import cga.io.ResultExporter;
import cga.io.SensorXMLReader;
import cga.io.SensorXMLWriter;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.operator.CrossoverOperator;
import cga.operator.RandomStepMutation;
import cga.operator.SelectionStrategy;
import cga.ui.AreaPanel.EditMode;

/**
 * Main Swing desktop window featuring interactive AreaPanel editing, XML export,
 * operator comparison benchmarks, K-coverage heatmap, and live ConvergencePanel chart.
 */
public class CoverageFrame extends JFrame {
	private static final long serialVersionUID = 4L;

	private AreaPanel pnlArea;
	private ConvergencePanel pnlConvergence;
	private ParameterPanel pnlParameter;
	private NetworkProblem currentProblem;
	private GenerationResult lastResult;

	public static void main(final String[] args) {
		SwingUtilities.invokeLater(CoverageFrame::new);
	}

	public CoverageFrame() {
		initialize();
		loadDefaultProblemQuietly();
	}

	private void initialize() {
		setTitle("CoverageGA 3.2.0 - K-Covered & Connected Sensor Network Optimizer");
		setSize(760, 700);
		setLocationRelativeTo(null);
		setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

		pnlParameter = new ParameterPanel(this);
		pnlArea = new AreaPanel();
		pnlConvergence = new ConvergencePanel();

		pnlArea.setTopologyChangeListener(updated -> {
			this.currentProblem = updated;
			this.lastResult = null;
			pnlParameter.appendInfo("Canvas updated: " + updated.sensorCount()
					+ " sensors, " + updated.hotspots().size() + " hotspots");
		});

		final JPanel rightContainer = new JPanel(new BorderLayout(4, 4));
		rightContainer.add(pnlArea, BorderLayout.CENTER);
		rightContainer.add(pnlConvergence, BorderLayout.SOUTH);

		final JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlParameter, rightContainer);
		splitPane.setDividerSize(2);
		splitPane.setDividerLocation(270);

		setLayout(new BorderLayout());
		setContentPane(splitPane);
		setVisible(true);
	}

	private void loadDefaultProblemQuietly() {
		try {
			final NetworkProblem defaultProb = SensorXMLReader.readFromResource("sensorler.xml");
			setProblem(defaultProb);
			pnlParameter.appendInfo("Loaded default: sensorler.xml (drag or click canvas to edit)");
		} catch (final Exception ignored) {
		}
	}

	public void setProblem(final NetworkProblem problem) {
		this.currentProblem = problem;
		this.lastResult = null;
		pnlConvergence.clear();
		pnlArea.setProblem(problem);
	}

	public void setCanvasEditMode(final EditMode mode) {
		pnlArea.setEditMode(mode);
	}

	public void setShowHeatmap(final boolean show) {
		pnlArea.setShowHeatmap(show);
	}

	public void setShowCommunicationLinks(final boolean show) {
		pnlArea.setShowCommunicationLinks(show);
	}

	private NetworkProblem syncProblemFromUi() {
		final ProblemParameters params = pnlParameter.readProblemParameters();
		final NetworkProblem synced = pnlArea.toCurrentProblem(params);
		this.currentProblem = synced;
		return synced;
	}

	public void calculateCurrentArea() {
		try {
			final NetworkProblem active = syncProblemFromUi();
			if (active.sensorCount() == 0) {
				JOptionPane.showMessageDialog(this, "Please add or load at least one sensor.", "Empty Network",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			final GridCoverageCalculator calc = new GridCoverageCalculator(false);
			final int area = calc.calculateCoveredArea(
					active.initialSensors(), active.hotspots(), active.parameters());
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
			final SelectionStrategy selection,
			final CrossoverOperator crossover,
			final boolean saveEliteSnapshots) {
		final NetworkProblem runProblem = pnlArea.toCurrentProblem(updatedParams);
		if (runProblem.sensorCount() == 0) {
			JOptionPane.showMessageDialog(this, "Please add or load at least one sensor.", "Empty Network",
					JOptionPane.WARNING_MESSAGE);
			pnlParameter.onOptimizationFinished(false);
			return;
		}

		this.currentProblem = runProblem;
		pnlConvergence.clear();

		final GeneticAlgorithm ga = new GeneticAlgorithm(
				runProblem,
				gaParams,
				new FitnessEvaluator(new GridCoverageCalculator(false)),
				selection,
				crossover,
				new RandomStepMutation(),
				true);

		ga.setNotifier(new GANotifier() {
			@Override
			public void onGenerationCompleted(final GenerationResult currentBest) {
				SwingUtilities.invokeLater(() -> pnlConvergence.recordGeneration(currentBest.bestChromosome().fitness()));
			}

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

	public void openBenchmarkDialog() {
		try {
			final NetworkProblem active = syncProblemFromUi();
			if (active.sensorCount() == 0) {
				JOptionPane.showMessageDialog(this, "Please add or load at least one sensor.", "Empty Network",
						JOptionPane.WARNING_MESSAGE);
				return;
			}
			final GAParameters gaParams = pnlParameter.readGAParameters();
			final BenchmarkDialog dialog = new BenchmarkDialog(this, active, gaParams);
			dialog.setVisible(true);
		} catch (final IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, "Invalid parameter: " + ex.getMessage(), "Input Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void exportCurrentXml() {
		try {
			final NetworkProblem active = syncProblemFromUi();
			final JFileChooser chooser = new JFileChooser(new File("."));
			chooser.setDialogTitle("Save Sensor Network XML");
			chooser.setFileFilter(new FileNameExtensionFilter("XML Files (*.xml)", "xml"));
			if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
				File target = chooser.getSelectedFile();
				if (!target.getName().toLowerCase().endsWith(".xml")) {
					target = new File(target.getAbsolutePath() + ".xml");
				}
				SensorXMLWriter.writeToFile(target, active);
				pnlParameter.appendInfo("Saved XML: " + target.getName());
			}
		} catch (final Exception ex) {
			JOptionPane.showMessageDialog(this, "Failed to save XML: " + ex.getMessage(), "XML Save Error",
					JOptionPane.ERROR_MESSAGE);
		}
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
