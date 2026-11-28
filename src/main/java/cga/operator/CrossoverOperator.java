package cga.operator;

import cga.model.Chromosome;

/**
 * Strategy interface for recombining two parent chromosomes into two offspring.
 */
public interface CrossoverOperator {
	Chromosome[] crossover(Chromosome parent1, Chromosome parent2);
}
