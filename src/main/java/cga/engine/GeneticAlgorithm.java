package cga.engine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import cga.model.Chromosome;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.NetworkProblem;
import cga.model.Sensor;
import cga.operator.CrossoverOperator;
import cga.operator.MutationOperator;
import cga.operator.RandomStepMutation;
import cga.operator.SelectionStrategy;
import cga.operator.SinglePointCrossover;
import cga.operator.TournamentSelection;

/**
 * Modular, parallel Genetic Algorithm engine for K-covered connected sensor network optimization.
 */
public class GeneticAlgorithm {
	private final NetworkProblem problem;
	private final GAParameters gaParams;
	private final FitnessEvaluator evaluator;
	private final SelectionStrategy selection;
	private final CrossoverOperator crossover;
	private final MutationOperator mutation;
	private final boolean parallelEvaluation;
	private GANotifier notifier;

	public GeneticAlgorithm(final NetworkProblem problem, final GAParameters gaParams) {
		this(
				problem,
				gaParams,
				new FitnessEvaluator(new GridCoverageCalculator(false)),
				new TournamentSelection(3),
				new SinglePointCrossover(),
				new RandomStepMutation(),
				true);
	}

	public GeneticAlgorithm(
			final NetworkProblem problem,
			final GAParameters gaParams,
			final FitnessEvaluator evaluator,
			final SelectionStrategy selection,
			final CrossoverOperator crossover,
			final MutationOperator mutation,
			final boolean parallelEvaluation) {
		this.problem = Objects.requireNonNull(problem);
		this.gaParams = Objects.requireNonNull(gaParams);
		this.evaluator = Objects.requireNonNull(evaluator);
		this.selection = Objects.requireNonNull(selection);
		this.crossover = Objects.requireNonNull(crossover);
		this.mutation = Objects.requireNonNull(mutation);
		this.parallelEvaluation = parallelEvaluation;
	}

	public void setNotifier(final GANotifier notifier) {
		this.notifier = notifier;
	}

	public GenerationResult run() {
		final long startTime = System.currentTimeMillis();
		final int popSize = gaParams.populationSize();
		final int sensorCount = problem.sensorCount();
		final int moveLimit = problem.parameters().movementLimit();

		Chromosome[] population = initializePopulation(popSize, sensorCount, moveLimit);
		evaluateAndSort(population);

		Chromosome globalBest = population[popSize - 1];
		int bestArea = computeArea(globalBest);
		GenerationResult bestResult = new GenerationResult(
				0, globalBest, problem.deploy(globalBest), bestArea, System.currentTimeMillis() - startTime);
		notifyImprovement(bestResult);
		notifyGeneration(bestResult);

		for (int gen = 1; gen <= gaParams.generationLimit(); gen++) {
			final List<Chromosome> nextGen = new ArrayList<>(popSize);

			final int eliteCount = Math.min(gaParams.elitismCount(), popSize);
			for (int e = 0; e < eliteCount; e++) {
				nextGen.add(population[popSize - 1 - e]);
			}

			final List<Chromosome> popList = Arrays.asList(population);
			while (nextGen.size() < popSize) {
				final Chromosome p1 = selection.select(popList);
				final Chromosome p2 = selection.select(popList);

				final Chromosome[] children;
				if (ThreadLocalRandom.current().nextFloat() <= gaParams.crossoverProbability()) {
					children = crossover.crossover(p1, p2);
				} else {
					children = new Chromosome[] { new Chromosome(p1.rawGenesCopy()), new Chromosome(p2.rawGenesCopy()) };
				}

				for (final Chromosome child : children) {
					if (nextGen.size() < popSize) {
						final Chromosome mutated = mutation.mutate(
								child, gaParams.mutationProbability(), moveLimit);
						nextGen.add(mutated);
					}
				}
			}

			population = nextGen.toArray(new Chromosome[0]);
			evaluateAndSort(population);

			final Chromosome genBest = population[popSize - 1];
			if (genBest.fitness() > globalBest.fitness()) {
				globalBest = genBest;
				bestArea = computeArea(globalBest);
				bestResult = new GenerationResult(
						gen, globalBest, problem.deploy(globalBest), bestArea, System.currentTimeMillis() - startTime);
				notifyImprovement(bestResult);
			}

			if (notifier != null) {
				notifier.onGenerationCompleted(new GenerationResult(
						gen, globalBest, bestResult.deployedSensors(), bestArea, System.currentTimeMillis() - startTime));
			}
		}

		final GenerationResult finalResult = new GenerationResult(
				gaParams.generationLimit(),
				globalBest,
				problem.deploy(globalBest),
				bestArea,
				System.currentTimeMillis() - startTime);

		if (notifier != null) {
			notifier.onMessage("Best " + globalBest + " Area:" + bestArea
					+ " Total Time:" + finalResult.elapsedMillis() + " ms");
			notifier.onFinished(finalResult);
		}
		return finalResult;
	}

	private Chromosome[] initializePopulation(final int popSize, final int sensorCount, final int moveLimit) {
		final Chromosome[] pop = new Chromosome[popSize];
		pop[0] = Chromosome.zero(sensorCount);
		for (int i = 1; i < popSize; i++) {
			pop[i] = Chromosome.random(sensorCount, moveLimit);
		}
		return pop;
	}

	private void evaluateAndSort(final Chromosome[] population) {
		if (parallelEvaluation) {
			Arrays.stream(population).parallel().forEach(chr -> {
				if (!chr.isEvaluated()) {
					chr.setFitness(evaluator.evaluate(chr, problem));
				}
			});
		} else {
			for (final Chromosome chr : population) {
				if (!chr.isEvaluated()) {
					chr.setFitness(evaluator.evaluate(chr, problem));
				}
			}
		}
		Arrays.sort(population, Comparator.naturalOrder());
	}

	private int computeArea(final Chromosome chr) {
		final List<Sensor> deployed = problem.deploy(chr);
		return evaluator.coverageCalculator().calculateCoveredArea(
				deployed, problem.hotspots(), problem.parameters());
	}

	private void notifyImprovement(final GenerationResult result) {
		if (notifier != null) {
			notifier.onGenerationImproved(result);
			notifier.onMessage("G(" + result.generation() + ") " + result.bestChromosome()
					+ " A:" + result.coveredArea());
		}
	}

	private void notifyGeneration(final GenerationResult result) {
		if (notifier != null) {
			notifier.onGenerationCompleted(result);
		}
	}
}
