package cga.operator;

import java.util.concurrent.ThreadLocalRandom;
import cga.model.Chromosome;
import cga.model.Movement;

/**
 * Per-gene random step mutation within [-movementLimit, +movementLimit].
 */
public class RandomStepMutation implements MutationOperator {
	@Override
	public Chromosome mutate(
			final Chromosome chromosome,
			final float mutationProbability,
			final int movementLimit) {
		if (movementLimit <= 0 || mutationProbability <= 0f) {
			return chromosome;
		}
		final Movement[] genes = chromosome.rawGenesCopy();
		final ThreadLocalRandom rng = ThreadLocalRandom.current();
		boolean mutated = false;

		for (int i = 0; i < genes.length; i++) {
			if (rng.nextFloat() <= mutationProbability) {
				final int dx = rng.nextInt(-movementLimit, movementLimit + 1);
				final int dy = rng.nextInt(-movementLimit, movementLimit + 1);
				genes[i] = new Movement(dx, dy);
				mutated = true;
			}
		}
		return mutated ? new Chromosome(genes) : chromosome;
	}
}
