package cga.engine;

import java.util.List;
import cga.model.Chromosome;
import cga.model.Hotspot;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Evaluates chromosome fitness with short-circuit feasibility checks:
 * 1. K-coverage constraint on all hotspots
 * 2. Network graph connectivity constraint
 * 3. Total covered area maximization
 */
public class FitnessEvaluator {
	public static final int INVALID_K_COVERAGE_PENALTY = -100_000_000;

	private final CoverageCalculator coverageCalculator;

	public FitnessEvaluator(final CoverageCalculator coverageCalculator) {
		this.coverageCalculator = coverageCalculator;
	}

	public int evaluate(final Chromosome chromosome, final NetworkProblem problem) {
		final List<Sensor> deployed = problem.deploy(chromosome);
		final ProblemParameters params = problem.parameters();

		// 1. Check K-coverage on all hotspots
		if (!isKCovered(deployed, problem.hotspots(), params)) {
			return INVALID_K_COVERAGE_PENALTY;
		}

		// 2. Check network connectivity
		final int penalty = ConnectivityAnalyzer.computeConnectivityPenalty(deployed, params.communicationRange());
		if (penalty > 0) {
			return -penalty;
		}

		// 3. Compute covered area
		return coverageCalculator.calculateCoveredArea(deployed, problem.hotspots(), params);
	}

	public boolean isKCovered(
			final List<Sensor> sensors,
			final List<Hotspot> hotspots,
			final ProblemParameters params) {
		final int kRequired = params.kCovered();
		if (kRequired <= 0 || hotspots.isEmpty()) {
			return true;
		}
		final double radiusSq = (double) params.sensorRadius() * params.sensorRadius();

		for (final Hotspot hotspot : hotspots) {
			int coveredBy = 0;
			for (final Sensor sensor : sensors) {
				if (hotspot.distanceSqTo(sensor) <= radiusSq) {
					coveredBy++;
					if (coveredBy >= kRequired) {
						break;
					}
				}
			}
			if (coveredBy < kRequired) {
				return false;
			}
		}
		return true;
	}

	public CoverageCalculator coverageCalculator() {
		return coverageCalculator;
	}
}
