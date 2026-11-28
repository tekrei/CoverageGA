package cga.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Encapsulates a complete K-covered connected sensor network optimization problem instance.
 * Replaces the legacy global Singleton state to enable thread-safe parallel runs.
 */
public final class NetworkProblem {
	private final ProblemParameters parameters;
	private final List<Sensor> initialSensors;
	private final List<Hotspot> hotspots;

	public NetworkProblem(
			final ProblemParameters parameters,
			final List<Sensor> initialSensors,
			final List<Hotspot> hotspots) {
		this.parameters = Objects.requireNonNull(parameters, "parameters must not be null");
		this.initialSensors = List.copyOf(Objects.requireNonNull(initialSensors, "initialSensors must not be null"));
		this.hotspots = List.copyOf(Objects.requireNonNull(hotspots, "hotspots must not be null"));
	}

	public ProblemParameters parameters() {
		return parameters;
	}

	public List<Sensor> initialSensors() {
		return initialSensors;
	}

	public List<Hotspot> hotspots() {
		return hotspots;
	}

	public int sensorCount() {
		return initialSensors.size();
	}

	public List<Sensor> deploy(final Chromosome chromosome) {
		final List<Sensor> deployed = new ArrayList<>(initialSensors.size());
		for (int i = 0; i < initialSensors.size(); i++) {
			deployed.add(initialSensors.get(i).move(chromosome.gene(i)));
		}
		return List.copyOf(deployed);
	}

	public NetworkProblem withParameters(final ProblemParameters updatedParameters) {
		return new NetworkProblem(updatedParameters, this.initialSensors, this.hotspots);
	}

	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder(parameters.toString());
		for (final Sensor s : initialSensors) {
			sb.append('\n').append(s);
		}
		for (final Hotspot h : hotspots) {
			sb.append('\n').append(h);
		}
		return sb.toString();
	}
}
