package cga.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import cga.engine.OperatorBenchmark;
import cga.engine.OperatorBenchmark.BenchmarkRow;
import cga.io.ResultExporter;
import cga.model.GAParameters;
import cga.model.NetworkProblem;

/**
 * Modal dialog for running multi-operator comparative benchmarks and exporting CSV/Markdown reports.
 */
public class BenchmarkDialog extends JDialog {
	private static final long serialVersionUID = 1L;

	private final NetworkProblem problem;
	private final GAParameters gaParams;
	private final DefaultTableModel tableModel;
	private final JSpinner spnRuns;
	private final JButton btnRun;
	private final JButton btnExport;
	private final JLabel lblStatus;
	private List<BenchmarkRow> lastRows;

	public BenchmarkDialog(final JFrame owner, final NetworkProblem problem, final GAParameters gaParams) {
		super(owner, "Operator Benchmark & Comparison Report", true);
		this.problem = problem;
		this.gaParams = gaParams;

		setSize(760, 360);
		setLocationRelativeTo(owner);
		setLayout(new BorderLayout(8, 8));

		final JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
		topBar.add(new JLabel("Runs per Combination:"));
		spnRuns = new JSpinner(new SpinnerNumberModel(5, 1, 50, 1));
		topBar.add(spnRuns);

		btnRun = new JButton("Run Benchmark");
		btnRun.addActionListener(e -> executeBenchmark());
		topBar.add(btnRun);

		btnExport = new JButton("Export Report (CSV & MD)");
		btnExport.setEnabled(false);
		btnExport.addActionListener(e -> exportReport());
		topBar.add(btnExport);

		lblStatus = new JLabel("Compares Tournament vs. Roulette Wheel and Single-Point vs. Uniform.");
		lblStatus.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
		topBar.add(lblStatus);

		add(topBar, BorderLayout.NORTH);

		final String[] columns = {
				"Selection", "Crossover", "Runs", "Min Fitness", "Mean Fitness",
				"Max Fitness", "Mean Area (px)", "Mean Time (ms)", "Feasible (%)"
		};
		tableModel = new DefaultTableModel(columns, 0) {
			@Override
			public boolean isCellEditable(final int row, final int column) {
				return false;
			}
		};

		final JTable table = new JTable(tableModel);
		table.setFillsViewportHeight(true);
		final JScrollPane scrollPane = new JScrollPane(table);
		scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
		add(scrollPane, BorderLayout.CENTER);
	}

	private void executeBenchmark() {
		final int runs = (Integer) spnRuns.getValue();
		btnRun.setEnabled(false);
		btnExport.setEnabled(false);
		tableModel.setRowCount(0);
		lblStatus.setText("Running " + (runs * 4) + " parallel GA experiments...");

		final Thread worker = new Thread(() -> {
			final List<BenchmarkRow> rows = OperatorBenchmark.runAllCombinations(problem, gaParams, runs);
			SwingUtilities.invokeLater(() -> {
				this.lastRows = rows;
				for (final BenchmarkRow r : rows) {
					tableModel.addRow(new Object[] {
							r.selectionName(),
							r.crossoverName(),
							r.runs(),
							r.minFitness(),
							String.format(Locale.ROOT, "%.1f", r.meanFitness()),
							r.maxFitness(),
							String.format(Locale.ROOT, "%.1f", r.meanCoveredArea()),
							String.format(Locale.ROOT, "%.1f", r.meanMillis()),
							String.format(Locale.ROOT, "%.1f%%", r.feasibleRatePercent())
					});
				}
				lblStatus.setText("Benchmark completed (" + runs + " runs per operator pair).");
				btnRun.setEnabled(true);
				btnExport.setEnabled(true);
			});
		}, "CoverageGA-Benchmark-Thread");
		worker.setDaemon(true);
		worker.start();
	}

	private void exportReport() {
		if (lastRows == null || lastRows.isEmpty()) {
			return;
		}
		final JFileChooser chooser = new JFileChooser(new File("."));
		chooser.setDialogTitle("Select Benchmark Report Base Name");
		if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
			final String base = chooser.getSelectedFile().getAbsolutePath().replaceFirst("\\.(csv|md)$", "");
			try {
				final File csvFile = new File(base + ".csv");
				final File mdFile = new File(base + ".md");
				ResultExporter.exportBenchmarkToCsv(csvFile, lastRows);
				ResultExporter.exportBenchmarkToMarkdown(
						mdFile, "Interactive GUI Problem", problem.parameters(), gaParams, (Integer) spnRuns.getValue(), lastRows);
				JOptionPane.showMessageDialog(this,
						"Saved reports:\n" + csvFile.getName() + "\n" + mdFile.getName(),
						"Benchmark Exported", JOptionPane.INFORMATION_MESSAGE);
			} catch (final Exception ex) {
				JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(),
						"Export Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}
}
