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

/**
 * Control panel for configuring sensor network and Genetic Algorithm parameters.
 */
public class ParameterPanel extends JPanel {
	private static final long serialVersionUID = 3L;

	private final CoverageFrame frame;
	private JFileChooser fileChooser;

	private JTextField txtSensorRadius;
	private JTextField txtAreaHeight;
	private JTextField txtAreaWidth;
	private JTextField txtKCovered;
	private JTextField txtMovementLimit;

	private JTextField txtGenerationLimit;
	private JTextField txtPopulationSize;
	private JTextField txtCrossoverProbability;
	private JTextField txtMutationProbability;

	private JCheckBox chkSaveEliteImage;
	private JButton btnLoadFromFile;
	private JButton btnCalculateArea;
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
		setPreferredSize(new Dimension(235, 480));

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

		addSectionHeader(formPanel, gbc, row++, "GA Parameters");
		txtGenerationLimit = new JTextField("50", 5);
		addFieldRow(formPanel, gbc, row++, "Generation Limit:", txtGenerationLimit);

		txtPopulationSize = new JTextField("30", 5);
		addFieldRow(formPanel, gbc, row++, "Population Size:", txtPopulationSize);

		txtCrossoverProbability = new JTextField("0.75", 5);
		addFieldRow(formPanel, gbc, row++, "Crossover Prob.:", txtCrossoverProbability);

		txtMutationProbability = new JTextField("0.2", 5);
		addFieldRow(formPanel, gbc, row++, "Mutation Prob.:", txtMutationProbability);

		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		chkSaveEliteImage = new JCheckBox("Save Elite Snapshots");
		formPanel.add(chkSaveEliteImage, gbc);

		btnLoadFromFile = new JButton("Load XML File");
		btnLoadFromFile.setMnemonic('l');
		btnLoadFromFile.addActionListener(e -> handleLoadFile());
		gbc.gridy = row++;
		formPanel.add(btnLoadFromFile, gbc);

		btnCalculateArea = new JButton("Calculate Area");
		btnCalculateArea.setMnemonic('a');
		btnCalculateArea.addActionListener(e -> frame.calculateCurrentArea());
		gbc.gridy = row++;
		formPanel.add(btnCalculateArea, gbc);

		btnRunGA = new JButton("Run GA");
		btnRunGA.setMnemonic('r');
		btnRunGA.addActionListener(e -> handleRunGA());
		gbc.gridy = row++;
		formPanel.add(btnRunGA, gbc);

		btnExportResult = new JButton("Export Result (JSON/CSV)");
		btnExportResult.setEnabled(false);
		btnExportResult.addActionListener(e -> frame.exportLastResult());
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
		gbc.weightx = 0.6;
		panel.add(new JLabel(labelText), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.4;
		panel.add(field, gbc);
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
				Integer.parseInt(txtMovementLimit.getText().trim()));
	}

	public GAParameters readGAParameters() {
		final int popSize = Integer.parseInt(txtPopulationSize.getText().trim());
		final int genLimit = Integer.parseInt(txtGenerationLimit.getText().trim());
		final float pc = Float.parseFloat(txtCrossoverProbability.getText().trim());
		final float pm = Float.parseFloat(txtMutationProbability.getText().trim());
		return new GAParameters(popSize, genLimit, pc, pm, Math.min(2, popSize - 1));
	}

	private void handleRunGA() {
		try {
			final ProblemParameters params = readProblemParameters();
			final GAParameters gaParams = readGAParameters();
			btnRunGA.setEnabled(false);
			btnExportResult.setEnabled(false);
			frame.startOptimization(params, gaParams, chkSaveEliteImage.isSelected());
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
