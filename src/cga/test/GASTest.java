package cga.test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import cga.data.SensorInfo;
import cga.ga.GANotifier;
import cga.ga.GeneticAlgorithm;
import cga.utility.JPGFileFilter;
import cga.utility.SensorXMLReader;

public class GASTest implements GANotifier {
	public static void main(final String[] args) {
		new GASTest().startTest();
	}

	@Override
	public void finished() {
		System.out.println("-----------------------------------");
	}

	@Override
	public void notify(final String message) {
		System.out.println(message);
	}

	private void redirectOutputToFile() {
		try {
			final File testsDir = new File("tests");
			if (!testsDir.exists()) {
				testsDir.mkdirs();
			}
			System.setOut(new PrintStream(new FileOutputStream("tests/log.txt"), true, StandardCharsets.UTF_8));
		} catch (final FileNotFoundException e) {
			e.printStackTrace();
		}
	}

	private void runGA(final int kCovered, final int movementLimit) {
		SensorXMLReader.readSensorInfo("sensorler2.xml");
		final SensorInfo sensorInfo = SensorInfo.getInstance();
		sensorInfo.saveEliteImage = true;
		sensorInfo.gaParameter.mutationProbability = 0.01f;
		sensorInfo.gaParameter.crossoverProbability = 0.75f;
		sensorInfo.gaParameter.populationSize = 100;
		sensorInfo.gaParameter.generationLimit = 2000;
		sensorInfo.parameter.kCovered = kCovered;
		sensorInfo.parameter.movementLimit = movementLimit;

		System.out.println(sensorInfo.onlyParameters());
		new GeneticAlgorithm(this).runGA();
		savePictures("kCovered_" + kCovered + "_movementLimit" + movementLimit);
	}

	private void savePictures(final String folderName) {
		final File folder = new File("tests/" + folderName);
		folder.mkdirs();
		final File[] files = new File(".").listFiles(new JPGFileFilter());
		if (files != null) {
			for (final File file : files) {
				file.renameTo(new File(folder, file.getName()));
			}
		}
		new File("tests/log.txt").renameTo(new File(folder, "log.txt"));
		redirectOutputToFile();
	}

	private void startTest() {
		redirectOutputToFile();
		final int[] kCovereds = { 1, 2, 3 };
		final int[] movementLimits = { 1, 2, 3, 4, 5 };

		for (final int kCovered : kCovereds) {
			for (final int movementLimit : movementLimits) {
				runGA(kCovered, movementLimit);
			}
		}
	}
}
