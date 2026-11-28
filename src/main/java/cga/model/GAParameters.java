package cga.model;

/**
 * Immutable configuration parameters for the Genetic Algorithm engine.
 */
public record GAParameters(
		int populationSize,
		int generationLimit,
		float crossoverProbability,
		float mutationProbability,
		int elitismCount) {

	public GAParameters {
		if (populationSize < 2) {
			throw new IllegalArgumentException("Population size must be at least 2.");
		}
		if (generationLimit < 1) {
			throw new IllegalArgumentException("Generation limit must be at least 1.");
		}
		if (crossoverProbability < 0f || crossoverProbability > 1f) {
			throw new IllegalArgumentException("Crossover probability must be in [0, 1].");
		}
		if (mutationProbability < 0f || mutationProbability > 1f) {
			throw new IllegalArgumentException("Mutation probability must be in [0, 1].");
		}
		if (elitismCount < 1 || elitismCount >= populationSize) {
			throw new IllegalArgumentException("Elitism count must be in [1, populationSize - 1].");
		}
	}

	public static GAParameters defaults() {
		return new GAParameters(30, 50, 0.75f, 0.2f, 2);
	}

	@Override
	public String toString() {
		return "PC:" + crossoverProbability + " PM:" + mutationProbability
				+ " NG:" + generationLimit + " NP:" + populationSize
				+ " E:" + elitismCount;
	}
}
