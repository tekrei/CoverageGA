package cga.operator;

import java.util.concurrent.ThreadLocalRandom;
import cga.model.Chromosome;
import cga.model.Movement;

/**
 * Uniform crossover operator swapping each gene independently with 50% probability.
 */
public class UniformCrossover implements CrossoverOperator {
	@Override
	public Chromosome[] crossover(final Chromosome parent1, final Chromosome parent2) {
		final int len = parent1.geneCount();
		final Movement[] g1 = parent1.rawGenesCopy();
		final Movement[] g2 = parent2.rawGenesCopy();
		final ThreadLocalRandom rng = ThreadLocalRandom.current();

		for (int i = 0; i < len; i++) {
			if (rng.nextBoolean()) {
				final Movement tmp = g1[i];
				g1[i] = g2[i];
				g2[i] = tmp;
			}
		}
		return new Chromosome[] { new Chromosome(g1), new Chromosome(g2) };
	}
}
