package cga.utility;

import java.util.Arrays;
import java.util.Comparator;
import cga.data.ga.Chromosome;

public class QubbleSortAlgorithm {
	private static final QubbleSortAlgorithm INSTANCE = new QubbleSortAlgorithm();

	public static QubbleSortAlgorithm getInstance() {
		return INSTANCE;
	}

	private QubbleSortAlgorithm() {
	}

	public void sort(final Chromosome[] chromosomes) {
		if (chromosomes != null && chromosomes.length > 1) {
			Arrays.sort(chromosomes, Comparator.comparingInt(Chromosome::getFitness));
		}
	}
}
