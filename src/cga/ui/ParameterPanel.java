package cga.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import cga.CoverageFrame;
import cga.data.Parameter;
import cga.data.SensorInfo;
import cga.data.ga.GAParameters;
import cga.utility.GUIUtility;
import cga.utility.SensorXMLReader;

public class ParameterPanel extends JPanel {
	private static final long serialVersionUID = 2L;

	private JButton btnCalculateArea;
	private JButton btnLoadFromFile;
	private JButton btnRunGA;
	private JCheckBox chkSaveEliteInfo;
	private final CoverageFrame frame;

	private JTextField txtAreaHeight;
	private JTextField txtAreaWidth;
	private JTextField txtCrossoverProbability;
	private JTextField txtGenerationLimit;
	private JTextArea txtInfo;
	private JTextField txtKCovered;
	private JTextField txtMovementLimit;
	private JTextField txtMutationProbability;
	private JTextField txtPopulationSize;
	private JTextField txtSensorRadius;

	public ParameterPanel(final CoverageFrame frame) {
		this.frame = frame;
		initialize();
	}

	private void addFieldRow(final JPanel panel, final GridBagConstraints gbc, final int row, final String labelText,
			final JTextField field) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.weightx = 0.6;
		panel.add(new JLabel(labelText), gbc);

		gbc.gridx = 1;
		gbc.weightx = 0.4;
		panel.add(field, gbc);
	}

	private void addSectionHeader(final JPanel panel, final GridBagConstraints gbc, final int row, final String title) {
		gbc.gridx = 0;
		gbc.gridy = row;
		gbc.gridwidth = 2;
		final JLabel lbl = new JLabel("<html><b>" + title + "</b></html>");
		panel.add(lbl, gbc);
		gbc.gridwidth = 1;
	}

	private void handleLoadFile() {
		final File selectedFile = GUIUtility.selectFile("xml");
		if (selectedFile != null) {
			SensorXMLReader.readSensorInfo(selectedFile);
			final Parameter p = SensorInfo.getInstance().parameter;
			txtAreaWidth.setText(Integer.toString(p.getAreaWidth()));
			txtAreaHeight.setText(Integer.toString(p.getAreaHeight()));
			txtSensorRadius.setText(Integer.toString(p.sensorRadius));
			txtKCovered.setText(Integer.toString(p.kCovered));
			frame.load();
		}
	}

	private void handleRunGA() {
		try {
			final SensorInfo info = SensorInfo.getInstance();
			if (info.getSensorCount() == 0) {
				JOptionPane.showMessageDialog(this, "Please load a sensor XML file first.", "No Sensors Loaded",
						JOptionPane.WARNING_MESSAGE);
				return;
			}

			final Parameter parameter = new Parameter();
			parameter.setAreaHeight(Integer.parseInt(txtAreaHeight.getText().trim()));
			parameter.setAreaWidth(Integer.parseInt(txtAreaWidth.getText().trim()));
			parameter.sensorRadius = Integer.parseInt(txtSensorRadius.getText().trim());
			parameter.kCovered = Integer.parseInt(txtKCovered.getText().trim());
			parameter.movementLimit = Integer.parseInt(txtMovementLimit.getText().trim());
			info.parameter = parameter;

			final GAParameters gap = new GAParameters();
			gap.mutationProbability = Float.parseFloat(txtMutationProbability.getText().trim());
			gap.crossoverProbability = Float.parseFloat(txtCrossoverProbability.getText().trim());
			gap.generationLimit = Integer.parseInt(txtGenerationLimit.getText().trim());
			gap.populationSize = Integer.parseInt(txtPopulationSize.getText().trim());
			info.gaParameter = gap;

			info.saveEliteImage = chkSaveEliteInfo.isSelected();

			btnRunGA.setEnabled(false);
			frame.startGAThread();
		} catch (final NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Invalid numeric parameter: " + ex.getMessage(), "Input Error",
					JOptionPane.ERROR_MESSAGE);
		}
	}

	public void enableRunButton() {
		btnRunGA.setEnabled(true);
	}

	public void info(final String message) {
		txtInfo.insert(message + "\n", 0);
	}

	private void initialize() {
		setLayout(new BorderLayout(4, 4));
		setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		setPreferredSize(new Dimension(215, 440));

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
		txtGenerationLimit = new JTextField("20", 5);
		addFieldRow(formPanel, gbc, row++, "Generation Limit:", txtGenerationLimit);

		txtPopulationSize = new JTextField("20", 5);
		addFieldRow(formPanel, gbc, row++, "Population Size:", txtPopulationSize);

		txtCrossoverProbability = new JTextField("0.7", 5);
		addFieldRow(formPanel, gbc, row++, "Crossover Prob.:", txtCrossoverProbability);

		txtMutationProbability = new JTextField("0.2", 5);
		addFieldRow(formPanel, gbc, row++, "Mutation Prob.:", txtMutationProbability);

		gbc.gridx = 0;
		gbc.gridy = row++;
		gbc.gridwidth = 2;
		chkSaveEliteInfo = new JCheckBox("Save Elite Information");
		formPanel.add(chkSaveEliteInfo, gbc);

		btnLoadFromFile = new JButton("Load File");
		btnLoadFromFile.setMnemonic('l');
		btnLoadFromFile.addActionListener(e -> handleLoadFile());
		gbc.gridy = row++;
		formPanel.add(btnLoadFromFile, gbc);

		btnCalculateArea = new JButton("Area");
		btnCalculateArea.setMnemonic('a');
		btnCalculateArea.addActionListener(e -> frame.calculateArea());
		gbc.gridy = row++;
		formPanel.add(btnCalculateArea, gbc);

		btnRunGA = new JButton("Run GA");
		btnRunGA.setMnemonic('r');
		btnRunGA.addActionListener(e -> handleRunGA());
		gbc.gridy = row++;
		formPanel.add(btnRunGA, gbc);

		add(formPanel, BorderLayout.NORTH);

		txtInfo = new JTextArea();
		txtInfo.setEditable(false);
		add(new JScrollPane(txtInfo), BorderLayout.CENTER);
	}
}
