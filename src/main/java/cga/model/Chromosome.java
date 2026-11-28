package cga.model;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Represents a candidate solution (movement vector for each sensor) in the GA population.
 */
public final class Chromosome implements Comparable<Chromosome> {
	private final Movement[] genes;
	private int fitness;
	private boolean evaluated;

	public Chromosome(final Movement[] genes) {
		this.genes = Arrays.copyOf(genes, genes.length);
		this.fitness = Integer.MIN_VALUE;
		this.evaluated = false;
	}

	public static Chromosome zero(final int sensorCount) {
		final Movement[] genes = new Movement[sensorCount];
		Arrays.fill(genes, Movement.ZERO);
		return new Chromosome(genes);
	}

	public static Chromosome random(final int sensorCount, final int movementLimit) {
		final Movement[] genes = new Movement[sensorCount];
		final ThreadLocalRandom rng = ThreadLocalRandom.current();
		for (int i = 0; i < sensorCount; i++) {
			final int dx = movementLimit == 0 ? 0 : rng.nextInt(-movementLimit, movementLimit + 1);
			final int dy = movementLimit == 0 ? 0 : rng.nextInt(-movementLimit, movementLimit + 1);
			genes[i] = new Movement(dx, dy);
		}
		return new Chromosome(genes);
	}

	public Movement gene(final int index) {
		return genes[index];
	}

	public int geneCount() {
		return genes.length;
	}

	public List<Movement> genes() {
		return List.of(genes);
	}

	public Movement[] rawGenesCopy() {
		return Arrays.copyOf(genes, genes.length);
	}

	public int fitness() {
		return fitness;
	}

	public boolean isEvaluated() {
		return evaluated;
	}

	public void setFitness(final int fitness) {
		this.fitness = fitness;
		this.evaluated = true;
	}

	@Override
	public int compareTo(final Chromosome other) {
		return Integer.compare(this.fitness, other.fitness);
	}

	@Override
	public String toString() {
		return "F:" + fitness;
	}
}
