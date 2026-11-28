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

public class GATest implements GANotifier {
	public static void main(final String[] args) {
		new GATest().startTest();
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

	private void runGA(final float mp, final float cp, final int ps) {
		SensorXMLReader.readSensorInfo("sensorler2.xml");
		final SensorInfo sensorInfo = SensorInfo.getInstance();
		sensorInfo.saveEliteImage = true;
		sensorInfo.gaParameter.mutationProbability = mp;
		sensorInfo.gaParameter.crossoverProbability = cp;
		sensorInfo.gaParameter.populationSize = ps;
		sensorInfo.gaParameter.generationLimit = 100;

		System.out.println(sensorInfo.onlyParameters());
		new GeneticAlgorithm(this).runGA();
		savePictures(mp + "_" + cp + "_" + ps);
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
		final float[] mutationProbability = { 0f, 0.05f, 0.1f };
		final float[] crossoverProbability = { 0.5f, 0.75f, 1f };
		final int[] populationSize = { 50, 100, 200 };

		for (final float mp : mutationProbability) {
			for (final float cp : crossoverProbability) {
				for (final int ps : populationSize) {
					runGA(mp, cp, ps);
				}
			}
		}
	}
}
