package cga.data.ga;

public class GAParameters {
	public float crossoverProbability = 0.7f;
	public int generationLimit = 20;
	public float mutationProbability = 0.2f;
	public int populationSize = 20;

	@Override
	public String toString() {
		return "PC:" + crossoverProbability + " PM:" + mutationProbability
				+ " NG:" + generationLimit + " NP:" + populationSize;
	}
}
