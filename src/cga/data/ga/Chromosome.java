package cga.data.ga;

import java.util.concurrent.ThreadLocalRandom;
import cga.data.SensorInfo;

public class Chromosome implements Cloneable {
	private int fitness;
	private final Movement[] genes;

	public Chromosome(final int sensorCount) {
		genes = new Movement[sensorCount];
		for (int i = 0; i < genes.length; i++) {
			genes[i] = new Movement(0, 0);
		}
	}

	public Chromosome(final int sensorCount, final boolean random) {
		genes = new Movement[sensorCount];
		if (random) {
			for (int i = 0; i < genes.length; i++) {
				genes[i] = new Movement(generateRandomMovement(), generateRandomMovement());
			}
		} else {
			for (int i = 0; i < genes.length; i++) {
				genes[i] = new Movement(0, 0);
			}
		}
	}

	@Override
	public Chromosome clone() {
		final Chromosome chr = new Chromosome(genes.length, false);
		for (int i = 0; i < genes.length; i++) {
			chr.setGene(i, genes[i] != null ? genes[i].copy() : new Movement(0, 0));
		}
		chr.setFitness(fitness);
		return chr;
	}

	public int generateRandomMovement() {
		final int limit = Math.max(0, SensorInfo.getInstance().parameter.movementLimit);
		return ThreadLocalRandom.current().nextInt(-limit, limit + 1);
	}

	public int getFitness() {
		return fitness;
	}

	public Movement getGene(final int i) {
		return genes[i];
	}

	public int getGeneCount() {
		return genes.length;
	}

	public Movement[] getGenes() {
		return genes;
	}

	public void setFitness(final int fitness) {
		this.fitness = fitness;
	}

	public void setGene(final int i, final Movement gene) {
		genes[i] = gene;
	}

	@Override
	public String toString() {
		return "F:" + fitness;
	}
}
