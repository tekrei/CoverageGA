package cga.engine;

import java.util.List;
import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Strategy interface for computing total covered area and k-coverage depth grid.
 */
public interface CoverageCalculator {
	int calculateCoveredArea(List<Sensor> sensors, List<Hotspot> hotspots, ProblemParameters parameters);

	int[] computeCoverageDepthGrid(List<Sensor> sensors, ProblemParameters parameters);
}
