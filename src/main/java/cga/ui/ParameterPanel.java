package cga.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

import cga.io.SensorXMLReader;
import cga.model.GAParameters;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.operator.CrossoverOperator;
import cga.operator.RouletteWheelSelection;
import cga.operator.SelectionStrategy;
import cga.operator.SinglePointCrossover;
import cga.operator.TournamentSelection;
import cga.operator.UniformCrossover;
import cga.ui.AreaPanel.EditMode;

/**
 * Control panel for configuring sensor network, interactive canvas editing mode,
 * GA operators, XML export, and comparative benchmark reports.
 */
public class ParameterPanel extends JPanel {
	private static final long serialVersionUID = 5L;

	private final CoverageFrame frame;
	private JFileChooser fileChooser;

	private JTextField txtSensorRadius;
	private JTextField txtAreaHeight;
	private JTextField txtAreaWidth;
	private JTextField txtKCovered;
	private JTextField txtMovementLimit;
	private JCheckBox chkClampBounds;

	private JTextField txtGenerationLimit;
	private JTextField txtPopulationSize;
	private JTextField txtCrossoverProbability;
	private JTextField txtMutationProbability;
	private JComboBox<String> cmbSelection;
	private JComboBox<String> cmbCrossover;
	private JComboBox<String> cmbEditMode;

	private JCheckBox chkShowHeatmap;
	private JCheckBox chkShowLinks;
	private JCheckBox chkSaveEliteImage;

	private JButton btnLoadFromFile;
	private JButton btnSaveXml;
	private JButton btnCalculateArea;
	private JButton btnBenchmark;
	private JButton btnExportResult;
	private JButton btnRunGA;
	private JTextArea txtInfo;

	public ParameterPanel(final CoverageFrame frame) {
		this.frame = frame;
		initialize();
	}

	private void initialize() {
		setLayout(new BorderLayout(4, 4));
		setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		setPreferredSize(new Dimension(265, 680));

		final JPanel formPanel = new JPanel(new GridBagLayout());
		final GridBagConstraints gbc = new GridBagConstraints();
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.insets = new Insets(2, 2, 2, 2);

		int row = 0;
		addSectionHeader(formPanel, gbc, row++, "Sensor Parameters");
		txtSensorRadius = new JTextField("50", 5);
		addFieldRow(formPanel, gbc, row++, "Radius:", txtSensorRadius);

		txtAreaHeight = new JTextField("400", 5);
		addFieldRow(formPanel, gbc, row++, "Height:", txtAreaHeight);

		txtAreaWidth = new JTextField("400", 5);
		addFieldRow(formPanel, gbc, row++, "Width:", txtAreaWidth);

		txtKCovered = new JTextField("2", 5);
		addFieldRow(formPanel, gbc, row++, "k-covered:", txtKCovered);

		txtMovementLimit = new JTextField("3", 5);
		addFieldRow(formPanel, gbc, row++, "Movement Limit:", txtMovementLimit);

		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		chkClampBounds = new JCheckBox("Clamp Sensors to Area Bounds", true);
		formPanel.add(chkClampBounds, gbc);

		addSectionHeader(formPanel, gbc, row++, "Interactive Canvas Editor");
		cmbEditMode = new JComboBox<>(new String[] {
				"Drag / Right-Click Delete",
				"Click to Add Sensor",
				"Click to Add Hotspot"
		});
		cmbEditMode.addActionListener(_ -> {
			final EditMode mode = switch (cmbEditMode.getSelectedIndex()) {
				case 1 -> EditMode.ADD_SENSOR;
				case 2 -> EditMode.ADD_HOTSPOT;
				default -> EditMode.VIEW_DRAG;
			};
			frame.setCanvasEditMode(mode);
		});
		addComboRow(formPanel, gbc, row++, "Mouse Mode:", cmbEditMode);

		addSectionHeader(formPanel, gbc, row++, "GA Parameters & Operators");
		txtGenerationLimit = new JTextField("50", 5);
		addFieldRow(formPanel, gbc, row++, "Generation Limit:", txtGenerationLimit);

		txtPopulationSize = new JTextField("30", 5);
		addFieldRow(formPanel, gbc, row++, "Population Size:", txtPopulationSize);

		txtCrossoverProbability = new JTextField("0.75", 5);
		addFieldRow(formPanel, gbc, row++, "Crossover Prob.:", txtCrossoverProbability);

		txtMutationProbability = new JTextField("0.2", 5);
		addFieldRow(formPanel, gbc, row++, "Mutation Prob.:", txtMutationProbability);

		cmbSelection = new JComboBox<>(new String[] { "Tournament (k=3)", "Roulette Wheel" });
		addComboRow(formPanel, gbc, row++, "Selection:", cmbSelection);

		cmbCrossover = new JComboBox<>(new String[] { "Single-Point", "Uniform" });
		addComboRow(formPanel, gbc, row++, "Crossover:", cmbCrossover);

		addSectionHeader(formPanel, gbc, row++, "Visualization & Output");
		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		chkShowHeatmap = new JCheckBox("Show K-Coverage Heatmap", true);
		chkShowHeatmap.addActionListener(_ -> frame.setShowHeatmap(chkShowHeatmap.isSelected()));
		formPanel.add(chkShowHeatmap, gbc);

		gbc.gridy = row++;
		chkShowLinks = new JCheckBox("Show Communication Links", true);
		chkShowLinks.addActionListener(_ -> frame.setShowCommunicationLinks(chkShowLinks.isSelected()));
		formPanel.add(chkShowLinks, gbc);

		gbc.gridy = row++;
		chkSaveEliteImage = new JCheckBox("Save Elite Snapshots");
		formPanel.add(chkSaveEliteImage, gbc);

		btnLoadFromFile = new JButton("Load XML File");
		btnLoadFromFile.setMnemonic('l');
		btnLoadFromFile.addActionListener(_ -> handleLoadFile());
		gbc.gridy = row++;
		formPanel.add(btnLoadFromFile, gbc);

		btnSaveXml = new JButton("Save Network XML");
		btnSaveXml.setMnemonic('s');
		btnSaveXml.addActionListener(_ -> frame.exportCurrentXml());
		gbc.gridy = row++;
		formPanel.add(btnSaveXml, gbc);

		btnCalculateArea = new JButton("Calculate Area");
		btnCalculateArea.setMnemonic('a');
		btnCalculateArea.addActionListener(_ -> frame.calculateCurrentArea());
		gbc.gridy = row++;
		formPanel.add(btnCalculateArea, gbc);

		btnRunGA = new JButton("Run GA");
		btnRunGA.setMnemonic('r');
		btnRunGA.addActionListener(_ -> handleRunGA());
		gbc.gridy = row++;
		formPanel.add(btnRunGA, gbc);

		btnBenchmark = new JButton("Compare Operators (Report)");
		btnBenchmark.setMnemonic('b');
		btnBenchmark.addActionListener(_ -> frame.openBenchmarkDialog());
		gbc.gridy = row++;
		formPanel.add(btnBenchmark, gbc);

		btnExportResult = new JButton("Export Result (JSON/CSV)");
		btnExportResult.setEnabled(false);
		btnExportResult.addActionListener(_ -> frame.exportLastResult());
		gbc.gridy = row++;
		formPanel.add(btnExportResult, gbc);

		add(formPanel, BorderLayout.NORTH);

		txtInfo = new JTextArea();
		txtInfo.setEditable(false);
		add(new JScrollPane(txtInfo), BorderLayout.CENTER);
	}

	private void addSectionHeader(final JPanel panel, final GridBagConstraints gbc, final int row, final String title) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.gridwidth = 2;
		panel.add(new JLabel("<html><b>" + title + "</b></html>"), gbc);
		gbc.gridwidth = 1;
	}

	private void addFieldRow(
			final JPanel panel,
			final GridBagConstraints gbc,
			final int row,
			final String labelText,
			final JTextField field) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.weightx = 0.52;
		panel.add(new JLabel(labelText), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.48;
		panel.add(field, gbc);
	}

	private void addComboRow(
			final JPanel panel,
			final GridBagConstraints gbc,
			final int row,
			final String labelText,
			final JComboBox<String> combo) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.weightx = 0.42;
		panel.add(new JLabel(labelText), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.58;
		panel.add(combo, gbc);
	}

	private File selectXmlFile() {
		if (fileChooser == null) {
			final File resDir = new File(SensorXMLReader.RESOURCES_DIR);
			fileChooser = new JFileChooser(resDir.isDirectory() ? resDir : new File("."));
		}
		fileChooser.resetChoosableFileFilters();
		fileChooser.setFileFilter(new FileNameExtensionFilter("XML Files (*.xml)", "xml"));
		return fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION ? fileChooser.getSelectedFile() : null;
	}

	private void handleLoadFile() {
		final File selectedFile = selectXmlFile();
		if (selectedFile == null) {
			return;
		}
		try {
			final NetworkProblem loaded = SensorXMLReader.readFromFile(selectedFile);
			final ProblemParameters p = loaded.parameters();
			txtAreaWidth.setText(Integer.toString(p.areaWidth()));
			txtAreaHeight.setText(Integer.toString(p.areaHeight()));
			txtSensorRadius.setText(Integer.toString(p.sensorRadius()));
			txtKCovered.setText(Integer.toString(p.kCovered()));
			txtMovementLimit.setText(Integer.toString(p.movementLimit()));
			chkClampBounds.setSelected(p.clampToBounds());
			frame.setProblem(loaded);
			appendInfo("Loaded: " + selectedFile.getName() + " (" + loaded.sensorCount() + " sensors)");
		} catch (final Exception ex) {
			JOptionPane.showMessageDialog(this, "Failed to load XML: " + ex.getMessage(), "Load Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public ProblemParameters readProblemParameters() {
		return new ProblemParameters(
				Integer.parseInt(txtAreaWidth.getText().trim()),
				Integer.parseInt(txtAreaHeight.getText().trim()),
				Integer.parseInt(txtSensorRadius.getText().trim()),
				Integer.parseInt(txtKCovered.getText().trim()),
				Integer.parseInt(txtMovementLimit.getText().trim()),
				chkClampBounds.isSelected());
	}

	public GAParameters readGAParameters() {
		final int popSize = Integer.parseInt(txtPopulationSize.getText().trim());
		final int genLimit = Integer.parseInt(txtGenerationLimit.getText().trim());
		final float pc = Float.parseFloat(txtCrossoverProbability.getText().trim());
		final float pm = Float.parseFloat(txtMutationProbability.getText().trim());
		return new GAParameters(popSize, genLimit, pc, pm, Math.min(2, popSize - 1));
	}

	public SelectionStrategy selectedSelectionStrategy() {
		return cmbSelection.getSelectedIndex() == 1
				? new RouletteWheelSelection()
				: new TournamentSelection(3);
	}

	public CrossoverOperator selectedCrossoverOperator() {
		return cmbCrossover.getSelectedIndex() == 1
				? new UniformCrossover()
				: new SinglePointCrossover();
	}

	private void handleRunGA() {
		try {
			final ProblemParameters params = readProblemParameters();
			final GAParameters gaParams = readGAParameters();
			btnRunGA.setEnabled(false);
			btnExportResult.setEnabled(false);
			frame.startOptimization(
					params,
					gaParams,
					selectedSelectionStrategy(),
					selectedCrossoverOperator(),
					chkSaveEliteImage.isSelected());
		} catch (final IllegalArgumentException ex) {
			JOptionPane.showMessageDialog(this, "Invalid parameter: " + ex.getMessage(), "Input Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void onOptimizationFinished(final boolean hasResult) {
		btnRunGA.setEnabled(true);
		btnExportResult.setEnabled(hasResult);
	}

	public void appendInfo(final String message) {
		txtInfo.insert(String.format(Locale.ROOT, "%s%n", message), 0);
	}
}
