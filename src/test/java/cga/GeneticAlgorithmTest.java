package cga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

import cga.engine.ConnectivityAnalyzer;
import cga.engine.FitnessEvaluator;
import cga.engine.GeneticAlgorithm;
import cga.engine.GridCoverageCalculator;
import cga.io.SensorXMLReader;
import cga.model.Chromosome;
import cga.model.GAParameters;
import cga.model.GenerationResult;
import cga.model.Hotspot;
import cga.model.Movement;
import cga.model.NetworkProblem;
import cga.model.ProblemParameters;
import cga.model.Sensor;
import cga.operator.RandomStepMutation;
import cga.operator.RouletteWheelSelection;
import cga.operator.UniformCrossover;

class GeneticAlgorithmTest {

	@Test
	void testXmlLoadingFromResources() throws Exception {
		final NetworkProblem problem = SensorXMLReader.readFromResource("sensorler.xml");
		assertNotNull(problem);
		assertEquals(20, problem.sensorCount());
		assertEquals(4, problem.hotspots().size());
		assertEquals(2, problem.parameters().kCovered());
	}

	@Test
	void testHeterogeneousSensorsAndBoundaryClamping() throws Exception {
		final String xml = """
				<?xml version="1.0" encoding="UTF-8"?>
				<SensorProblem areaWidth="200" areaHeight="200">
					<Sensors radius="40">
						<Sensor x="195" y="195" radius="70" />
						<Sensor x="10" y="10" />
					</Sensors>
					<Hotspots kCovered="1">
						<Hotspot x="150" y="150" />
					</Hotspots>
				</SensorProblem>
				""";
		final NetworkProblem problem = SensorXMLReader.readFromStream(
				new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));

		assertEquals(70, problem.initialSensors().get(0).effectiveRadius(40));
		assertEquals(40, problem.initialSensors().get(1).effectiveRadius(40));

		final Chromosome outOfBoundsMove = new Chromosome(new Movement[] {
				new Movement(50, 50),
				new Movement(-50, -50)
		});
		final List<Sensor> deployed = problem.deploy(outOfBoundsMove);
		assertEquals(200f, deployed.get(0).x());
		assertEquals(200f, deployed.get(0).y());
		assertEquals(0f, deployed.get(1).x());
		assertEquals(0f, deployed.get(1).y());
	}

	@Test
	void testConnectivityAnalyzer() {
		final Sensor s1 = new Sensor(0, 0, 0);
		final Sensor s2 = new Sensor(1, 80, 0);
		final Sensor s3 = new Sensor(2, 300, 300);

		assertEquals(1, ConnectivityAnalyzer.countConnectedComponents(List.of(s1, s2), 50));
		assertEquals(2, ConnectivityAnalyzer.countConnectedComponents(List.of(s1, s2, s3), 50));
	}

	@Test
	void testKCoverageAndGridArea() {
		final ProblemParameters params = new ProblemParameters(200, 200, 50, 2, 3);
		final List<Sensor> sensors = List.of(
				new Sensor(0, 100, 100),
				new Sensor(1, 110, 100));
		final List<Hotspot> hotspots = List.of(new Hotspot(0, 105, 100));

		final GridCoverageCalculator calculator = new GridCoverageCalculator(false);
		final FitnessEvaluator evaluator = new FitnessEvaluator(calculator);

		assertTrue(evaluator.isKCovered(sensors, hotspots, params));
		final int area = calculator.calculateCoveredArea(sensors, hotspots, params);
		assertTrue(area > 7500 && area < 9500, "Expected overlapping two-circle area, got: " + area);
	}

	@Test
	void testParallelGARunWithRouletteAndUniformCrossover() throws Exception {
		final NetworkProblem problem = SensorXMLReader.readFromResource("sensor.xml");
		final GAParameters gaParams = new GAParameters(30, 25, 0.8f, 0.2f, 2);

		final FitnessEvaluator evaluator = new FitnessEvaluator(new GridCoverageCalculator(false));
		final int baselineFitness = evaluator.evaluate(Chromosome.zero(problem.sensorCount()), problem);

		final GeneticAlgorithm ga = new GeneticAlgorithm(
				problem,
				gaParams,
				evaluator,
				new RouletteWheelSelection(),
				new UniformCrossover(),
				new RandomStepMutation(),
				true);
		final GenerationResult result = ga.run();

		assertNotNull(result);
		assertFalse(result.deployedSensors().isEmpty());
		assertTrue(result.bestChromosome().fitness() >= baselineFitness);
	}
}
