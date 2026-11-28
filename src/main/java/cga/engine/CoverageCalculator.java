package cga.engine;

import java.util.List;
import cga.model.Hotspot;
import cga.model.ProblemParameters;
import cga.model.Sensor;

/**
 * Strategy interface for computing total covered area of a sensor deployment.
 */
public interface CoverageCalculator {
	int calculateCoveredArea(List<Sensor> sensors, List<Hotspot> hotspots, ProblemParameters parameters);
}
