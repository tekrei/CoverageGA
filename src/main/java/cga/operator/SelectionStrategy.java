package cga.operator;

import java.util.List;
import cga.model.Chromosome;

/**
 * Strategy interface for parent selection in the Genetic Algorithm.
 */
public interface SelectionStrategy {
	Chromosome select(List<Chromosome> sortedPopulation);
}
