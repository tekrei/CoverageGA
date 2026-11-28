package cga.engine;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import cga.model.Sensor;

/**
 * Stateless graph connectivity analyzer for wireless sensor networks.
 * Computes connected components via iterative BFS and inter-component minimum distances.
 */
public final class ConnectivityAnalyzer {
	private ConnectivityAnalyzer() {
	}

	public static int countConnectedComponents(final List<Sensor> sensors, final double communicationRange) {
		final int n = sensors.size();
		if (n == 0) {
			return 0;
		}
		final double rangeSq = communicationRange * communicationRange;
		final boolean[] visited = new boolean[n];
		final Deque<Integer> queue = new ArrayDeque<>();
		int components = 0;

		for (int i = 0; i < n; i++) {
			if (!visited[i]) {
				components++;
				visited[i] = true;
				queue.add(i);
				while (!queue.isEmpty()) {
					final int curr = queue.poll();
					final Sensor s1 = sensors.get(curr);
					for (int next = 0; next < n; next++) {
						if (!visited[next] && s1.distanceSqTo(sensors.get(next)) <= rangeSq) {
							visited[next] = true;
							queue.add(next);
						}
					}
				}
			}
		}
		return components;
	}

	public static int computeConnectivityPenalty(final List<Sensor> sensors, final double communicationRange) {
		final int n = sensors.size();
		if (n <= 1) {
			return 0;
		}
		final double rangeSq = communicationRange * communicationRange;
		final int[] componentIds = new int[n];
		final List<List<Sensor>> components = new ArrayList<>();
		final Deque<Integer> queue = new ArrayDeque<>();

		for (int i = 0; i < n; i++) {
			if (componentIds[i] == 0) {
				final int compId = components.size() + 1;
				final List<Sensor> group = new ArrayList<>();
				componentIds[i] = compId;
				group.add(sensors.get(i));
				queue.add(i);

				while (!queue.isEmpty()) {
					final int curr = queue.poll();
					final Sensor s1 = sensors.get(curr);
					for (int next = 0; next < n; next++) {
						if (componentIds[next] == 0 && s1.distanceSqTo(sensors.get(next)) <= rangeSq) {
							componentIds[next] = compId;
							group.add(sensors.get(next));
							queue.add(next);
						}
					}
				}
				components.add(group);
			}
		}

		final int compCount = components.size();
		if (compCount <= 1) {
			return 0;
		}

		int totalDistance = 0;
		for (int i = 0; i < compCount; i++) {
			for (int j = i + 1; j < compCount; j++) {
				totalDistance += minDistanceBetween(components.get(i), components.get(j));
			}
		}
		return totalDistance * compCount;
	}

	private static int minDistanceBetween(final List<Sensor> g1, final List<Sensor> g2) {
		double minSq = Double.MAX_VALUE;
		for (final Sensor s1 : g1) {
			for (final Sensor s2 : g2) {
				final double distSq = s1.distanceSqTo(s2);
				if (distSq < minSq) {
					minSq = distSq;
				}
			}
		}
		return minSq == Double.MAX_VALUE ? 0 : (int) Math.sqrt(minSq);
	}
}
