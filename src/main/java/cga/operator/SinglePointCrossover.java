package cga.operator;

import java.util.concurrent.ThreadLocalRandom;
import cga.model.Chromosome;
import cga.model.Movement;

/**
 * Single-point crossover operator producing two independent offspring chromosomes.
 */
public class SinglePointCrossover implements CrossoverOperator {
	@Override
	public Chromosome[] crossover(final Chromosome parent1, final Chromosome parent2) {
		final int len = parent1.geneCount();
		final Movement[] g1 = parent1.rawGenesCopy();
		final Movement[] g2 = parent2.rawGenesCopy();

		if (len > 1) {
			final int cutPoint = ThreadLocalRandom.current().nextInt(1, len);
			for (int i = cutPoint; i < len; i++) {
				final Movement tmp = g1[i];
				g1[i] = g2[i];
				g2[i] = tmp;
			}
		}
		return new Chromosome[] { new Chromosome(g1), new Chromosome(g2) };
	}
}
