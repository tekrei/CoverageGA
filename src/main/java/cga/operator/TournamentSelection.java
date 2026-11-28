package cga.operator;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import cga.model.Chromosome;

/**
 * K-way Tournament Selection operator.
 */
public class TournamentSelection implements SelectionStrategy {
	private final int tournamentSize;

	public TournamentSelection(final int tournamentSize) {
		if (tournamentSize < 1) {
			throw new IllegalArgumentException("Tournament size must be >= 1");
		}
		this.tournamentSize = tournamentSize;
	}

	@Override
	public Chromosome select(final List<Chromosome> population) {
		final int n = population.size();
		final ThreadLocalRandom rng = ThreadLocalRandom.current();
		Chromosome best = population.get(rng.nextInt(n));
		for (int i = 1; i < tournamentSize; i++) {
			final Chromosome candidate = population.get(rng.nextInt(n));
			if (candidate.fitness() > best.fitness()) {
				best = candidate;
			}
		}
		return best;
	}
}
