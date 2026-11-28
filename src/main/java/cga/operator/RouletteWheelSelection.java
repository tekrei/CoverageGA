package cga.operator;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import cga.model.Chromosome;

/**
 * Fitness-proportionate Roulette Wheel Selection supporting negative penalty fitness values
 * via minimum-fitness offset shifting.
 */
public class RouletteWheelSelection implements SelectionStrategy {
	@Override
	public Chromosome select(final List<Chromosome> population) {
		final int n = population.size();
		if (n == 1) {
			return population.get(0);
		}

		long minFitness = Long.MAX_VALUE;
		for (final Chromosome chr : population) {
			if (chr.fitness() < minFitness) {
				minFitness = chr.fitness();
			}
		}

		final long shift = (minFitness <= 0) ? (-minFitness + 1L) : 0L;
		long totalWeight = 0L;
		final long[] cumulative = new long[n];
		for (int i = 0; i < n; i++) {
			totalWeight += (population.get(i).fitness() + shift);
			cumulative[i] = totalWeight;
		}

		if (totalWeight <= 0L) {
			return population.get(ThreadLocalRandom.current().nextInt(n));
		}

		final long pick = ThreadLocalRandom.current().nextLong(totalWeight);
		for (int i = 0; i < n; i++) {
			if (pick < cumulative[i]) {
				return population.get(i);
			}
		}
		return population.get(n - 1);
	}
}
