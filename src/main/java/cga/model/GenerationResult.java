package cga.model;

import java.util.List;

/**
 * Snapshot of the best solution discovered at a given generation or at the end of a run.
 */
public record GenerationResult(
		int generation,
		Chromosome bestChromosome,
		List<Sensor> deployedSensors,
		int coveredArea,
		long elapsedMillis) {
}
