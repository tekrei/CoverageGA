package cga.ga;

import java.awt.Graphics2D;
import java.util.Random;
import java.util.Vector;
import java.util.concurrent.ThreadLocalRandom;

import cga.data.Sensor;
import cga.data.SensorInfo;
import cga.data.ga.Chromosome;
import cga.data.ga.GAParameters;
import cga.data.ga.Movement;
import cga.utility.GeneticAlgorithmUtility;
import cga.utility.QubbleSortAlgorithm;

public class GeneticAlgorithm {
	public static final Random RANDOM_NUMBER_GENERATOR = new Random();

	public static void main(final String[] args) {
		try {
			final GeneticAlgorithm ga = new GeneticAlgorithm();
			ga.runGA();
		} catch (final Exception e) {
			e.printStackTrace();
		}
	}

	Chromosome best;
	private GeneticAlgorithmUtility gaUtility;
	private GAParameters gpa;
	private GANotifier notifier;
	Chromosome[] population;
	private SensorInfo sensorInfo;
	private Vector<Sensor> initialSensors;

	public GeneticAlgorithm() {
		init(null);
	}

	public GeneticAlgorithm(final GANotifier notifier) {
		init(null);
		this.setNotifier(notifier);
	}

	public GeneticAlgorithm(final Graphics2D g2d) {
		init(g2d);
	}

	private void calculateAndSort() {
		for (final Chromosome chr : population) {
			chr.setFitness(calculateFitness(chr));
		}
		QubbleSortAlgorithm.getInstance().sort(population);
	}

	public int calculateFitness(final Chromosome chr) {
		final Vector<Sensor> sensors = createMovedSensors(chr);
		return gaUtility.calculateFitness(sensors, sensorInfo);
	}

	private Vector<Sensor> createMovedSensors(final Chromosome chr) {
		final Vector<Sensor> sensors = new Vector<>(initialSensors.size());
		for (int i = 0; i < initialSensors.size(); i++) {
			sensors.add(gaUtility.applyMovement(initialSensors.get(i), chr.getGene(i)));
		}
		return sensors;
	}

	private void crossover() {
		if (gpa.populationSize < 4 || sensorInfo.getSensorCount() == 0) {
			return;
		}
		if (ThreadLocalRandom.current().nextFloat() <= gpa.crossoverProbability) {
			final Chromosome parent1 = population[gpa.populationSize - 1].clone();
			final Chromosome parent2 = population[gpa.populationSize - 2].clone();
			crossover(parent1, parent2);
			population[0] = parent1;
			population[1] = parent2;
		}
	}

	private void crossover(final Chromosome parent1, final Chromosome parent2) {
		final int geneCount = parent1.getGeneCount();
		if (geneCount == 0) {
			return;
		}
		final int cutPoint = ThreadLocalRandom.current().nextInt(geneCount);
		for (int i = cutPoint; i < geneCount; i++) {
			final Movement temp = parent1.getGene(i);
			parent1.setGene(i, parent2.getGene(i));
			parent2.setGene(i, temp);
		}
	}

	private void elitism(final int generation) {
		final Chromosome tempBest = population[population.length - 1];
		if (best.getFitness() <= tempBest.getFitness()) {
			best = tempBest.clone();
			final Vector<Sensor> eliteSensors = createMovedSensors(best);
			sensorInfo.setSensors(eliteSensors);
			final int eliteArea = gaUtility.calculateArea(eliteSensors, sensorInfo,
					"elite_" + generation + "_" + best.getFitness(), sensorInfo.saveEliteImage);
			notify("G(" + generation + ") " + best + " A:" + eliteArea);
		}
	}

	private Chromosome generateRandomChromosome() {
		return new Chromosome(sensorInfo.getSensorCount(), true);
	}

	private void init(final Graphics2D g2d) {
		sensorInfo = SensorInfo.getInstance();
		gaUtility = GeneticAlgorithmUtility.getInstance();
		gaUtility.initImage(g2d);
	}

	private Chromosome[] initializePopulation() {
		final int popSize = Math.max(2, gpa.populationSize);
		final Chromosome[] pop = new Chromosome[popSize];
		for (int i = 0; i < pop.length; i++) {
			pop[i] = generateRandomChromosome();
		}
		pop[0] = new Chromosome(sensorInfo.getSensorCount());
		return pop;
	}

	private void mutate() {
		if (sensorInfo.getSensorCount() == 0) {
			return;
		}
		if (ThreadLocalRandom.current().nextFloat() <= gpa.mutationProbability) {
			final int half = Math.max(1, gpa.populationSize / 2);
			for (int i = 0; i < half; i++) {
				mutate(population[i]);
			}
		}
	}

	private void mutate(final Chromosome chr) {
		final int geneCount = chr.getGeneCount();
		if (geneCount == 0) {
			return;
		}
		final int point = ThreadLocalRandom.current().nextInt(geneCount);
		chr.setGene(point, new Movement(chr.generateRandomMovement(), chr.generateRandomMovement()));
	}

	private void notify(final String log) {
		if (notifier != null) {
			notifier.notify(log);
		}
	}

	public void runGA() {
		try {
			final long startTime = System.currentTimeMillis();
			gpa = sensorInfo.gaParameter;

			initialSensors = new Vector<>(sensorInfo.getSensorCount());
			for (final Sensor s : sensorInfo.getSensors()) {
				initialSensors.add(new Sensor(s.getId(), s.getX(), s.getY()));
			}

			population = initializePopulation();
			best = new Chromosome(sensorInfo.getSensorCount());
			best.setFitness(calculateFitness(best));

			int generation = 0;
			System.out.println("sensorInfo:" + sensorInfo.onlyParameters());
			while (generation < gpa.generationLimit) {
				calculateAndSort();
				crossover();
				mutate();
				elitism(generation);
				generation++;
			}
			notify("Best " + best + " Total Time:" + (System.currentTimeMillis() - startTime) + " ms");
		} catch (final Exception e) {
			e.printStackTrace();
		} finally {
			if (notifier != null) {
				notifier.finished();
			}
		}
	}

	public void setNotifier(final GANotifier notifier) {
		this.notifier = notifier;
	}
}
