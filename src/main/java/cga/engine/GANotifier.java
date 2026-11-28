package cga.engine;

import cga.model.GenerationResult;

/**
 * Observer callback interface for receiving GA progress updates.
 */
public interface GANotifier {
	default void onGenerationImproved(GenerationResult result) {
	}

	default void onMessage(String message) {
	}

	default void onFinished(GenerationResult finalResult) {
	}
}
