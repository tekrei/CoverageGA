package cga.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Lightweight live convergence chart plotting best fitness across generations.
 */
public class ConvergencePanel extends JPanel {
	private static final long serialVersionUID = 1L;

	private final List<Integer> fitnessHistory = new ArrayList<>();

	public ConvergencePanel() {
		setPreferredSize(new Dimension(420, 130));
		setBackground(Color.WHITE);
		setBorder(BorderFactory.createTitledBorder("Fitness Convergence"));
	}

	public void clear() {
		fitnessHistory.clear();
		repaint();
	}

	public void recordGeneration(final int fitness) {
		fitnessHistory.add(fitness);
		repaint();
	}

	@Override
	protected void paintComponent(final Graphics g) {
		super.paintComponent(g);
		final Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		final int padLeft = 58;
		final int padRight = 16;
		final int padTop = 20;
		final int padBottom = 22;

		final int plotW = getWidth() - padLeft - padRight;
		final int plotH = getHeight() - padTop - padBottom;
		if (plotW <= 10 || plotH <= 10) {
			return;
		}

		// Axes
		g2.setColor(new Color(148, 163, 184));
		g2.drawLine(padLeft, padTop, padLeft, padTop + plotH);
		g2.drawLine(padLeft, padTop + plotH, padLeft + plotW, padTop + plotH);

		if (fitnessHistory.isEmpty()) {
			g2.setColor(Color.GRAY);
			g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 11));
			g2.drawString("Run GA to plot fitness convergence...", padLeft + 15, padTop + plotH / 2);
			return;
		}

		int minVal = Integer.MAX_VALUE;
		int maxVal = Integer.MIN_VALUE;
		for (final int val : fitnessHistory) {
			if (val < minVal) minVal = val;
			if (val > maxVal) maxVal = val;
		}
		if (minVal == maxVal) {
			minVal -= 1;
			maxVal += 1;
		}

		g2.setColor(new Color(71, 85, 105));
		g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
		g2.drawString(Integer.toString(maxVal), 6, padTop + 8);
		g2.drawString(Integer.toString(minVal), 6, padTop + plotH);
		g2.drawString("Gen 0", padLeft, padTop + plotH + 14);
		g2.drawString("Gen " + (fitnessHistory.size() - 1), padLeft + plotW - 36, padTop + plotH + 14);

		final Path2D.Double path = new Path2D.Double();
		final int count = fitnessHistory.size();
		for (int i = 0; i < count; i++) {
			final double xRatio = (count == 1) ? 0.5 : (double) i / (count - 1);
			final double yRatio = (double) (fitnessHistory.get(i) - minVal) / (maxVal - minVal);
			final double px = padLeft + xRatio * plotW;
			final double py = padTop + plotH - (yRatio * plotH);
			if (i == 0) {
				path.moveTo(px, py);
			} else {
				path.lineTo(px, py);
			}
		}

		g2.setColor(new Color(37, 99, 235));
		g2.setStroke(new BasicStroke(2.0f));
		g2.draw(path);
	}
}
