package cga.operator;

import cga.model.Chromosome;

/**
 * Strategy interface for mutating a chromosome.
 */
public interface MutationOperator {
	Chromosome mutate(Chromosome chromosome, float mutationProbability, int movementLimit);
}
