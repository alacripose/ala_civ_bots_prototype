package dev.ensouled.core;

import java.util.Map;

/**
 * One recipe this mind knows, with where it learned it and how often it has succeeded.
 *
 * <p>Provenance is part of the record: a recipe seen by this body ({@code self}) is not the same
 * claim as one reported by a peer ({@code peer:...}), and neither is a substitute for performing
 * the work. The count is a reinforcement count, not an authorization.
 */
public record LearnedRecipe(String recipeId, String outputId, int outputCount,
		Map<String, Integer> inputs, long learnedTick, String learnedFrom, int successes) {

	public LearnedRecipe {
		inputs = Map.copyOf(inputs == null ? Map.of() : inputs);
	}

	public LearnedRecipe reinforced(long tick, String source) {
		return new LearnedRecipe(recipeId, outputId, outputCount, inputs, learnedTick, learnedFrom,
				Math.max(1, successes + 1));
	}

	public CraftProposal proposal() {
		return new CraftProposal(recipeId, outputId, outputCount, inputs, false);
	}
}
