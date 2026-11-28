package cga;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cga.engine.ConnectivityAnalyzer;
import cga.engine.FitnessEvaluator;
import cga.engine.GeneticAlgorithm;
import cga.engine.GridCoverageCalculator;
import cga.engine.OperatorBenchmark;
import cga.engine.OperatorBenchmark.BenchmarkRow;
import cga.io.ResultExporter;
import cga.io.SensorXMLReader;
import cga.io.SensorXMLWriter;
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
	void testXmlRoundTripExportAndReload(@TempDir final Path tempDir) throws Exception {
		final ProblemParameters params = new ProblemParameters(350, 300, 45, 2, 4, true);
		final List<Sensor> sensors = List.of(
				new Sensor(0, 100, 120),
				new Sensor(1, 200, 180, 65));
		final List<Hotspot> hotspots = List.of(new Hotspot(0, 150, 150));
		final NetworkProblem original = new NetworkProblem(params, sensors, hotspots);

		final File xmlFile = tempDir.resolve("exported_network.xml").toFile();
		SensorXMLWriter.writeToFile(xmlFile, original);

		final NetworkProblem reloaded = SensorXMLReader.readFromFile(xmlFile);
		assertEquals(350, reloaded.parameters().areaWidth());
		assertEquals(300, reloaded.parameters().areaHeight());
		assertEquals(45, reloaded.parameters().sensorRadius());
		assertEquals(2, reloaded.parameters().kCovered());
		assertEquals(2, reloaded.sensorCount());
		assertEquals(65, reloaded.initialSensors().get(1).effectiveRadius(45));
		assertEquals(1, reloaded.hotspots().size());
	}

	@Test
	void testOperatorBenchmarkAndReportExport(@TempDir final Path tempDir) throws Exception {
		final NetworkProblem problem = SensorXMLReader.readFromResource("sensor.xml");
		final GAParameters gaParams = new GAParameters(20, 15, 0.75f, 0.15f, 2);

		final List<BenchmarkRow> rows = OperatorBenchmark.runAllCombinations(problem, gaParams, 2);
		assertEquals(4, rows.size());
		for (final BenchmarkRow row : rows) {
			assertEquals(2, row.runs());
			assertTrue(row.maxFitness() >= row.minFitness());
		}

		final File csvFile = tempDir.resolve("benchmark.csv").toFile();
		final File mdFile = tempDir.resolve("benchmark.md").toFile();
		ResultExporter.exportBenchmarkToCsv(csvFile, rows);
		ResultExporter.exportBenchmarkToMarkdown(mdFile, "sensor.xml", problem.parameters(), gaParams, 2, rows);

		assertTrue(csvFile.exists() && csvFile.length() > 50);
		assertTrue(mdFile.exists() && mdFile.length() > 100);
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
