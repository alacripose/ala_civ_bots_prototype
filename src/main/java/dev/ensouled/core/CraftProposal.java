package dev.ensouled.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A craft the body could attempt now, read from the world's own recipe graph.
 *
 * <p>Nothing in this record decides what an agent may make. The recipe id, output and ingredients
 * come from the server's {@code RecipeManager}; the mind only decides whether to try an unknown
 * recipe, repeat a known one, or leave it. The input map is part of the record so a recipe learned
 * by one body can be stated to another without shipping a catalog of allowed outputs.
 */
public record CraftProposal(String recipeId, String outputId, int outputCount,
		Map<String, Integer> inputs, boolean needsTable) {

	public CraftProposal {
		inputs = Map.copyOf(inputs == null ? Map.of() : inputs);
	}

	/** A stable, human-readable input signature; item ids sort, so two discoveries compare. */
	public String encodeInputs() {
		StringBuilder encoded = new StringBuilder();
		inputs.entrySet().stream()
				.sorted(Map.Entry.comparingByKey())
				.forEach(entry -> {
					if (encoded.length() > 0) {
						encoded.append(';');
					}
					encoded.append(entry.getKey()).append('=').append(entry.getValue());
				});
		return encoded.toString();
	}

	/** Parse the signature a peer stated. A malformed line is not a recipe, so it is rejected. */
	public static Map<String, Integer> decodeInputs(String encoded) {
		Map<String, Integer> parsed = new LinkedHashMap<>();
		if (encoded == null || encoded.isBlank()) {
			return parsed;
		}
		for (String part : encoded.split(";")) {
			int equals = part.indexOf('=');
			if (equals <= 0 || equals == part.length() - 1) {
				return Map.of();
			}
			try {
				int count = Integer.parseInt(part.substring(equals + 1));
				if (count <= 0) {
					return Map.of();
				}
				parsed.put(part.substring(0, equals), count);
			} catch (NumberFormatException malformed) {
				return Map.of();
			}
		}
		return parsed;
	}

	/**
	 * A recipe a peer stated (TEACH). The message carries no authority: the recipient records it as
	 * something another mind reported, and still has to perform the craft itself before claiming it.
	 */
	public static Optional<CraftProposal> fromMessage(AgentMessage message) {
		if (message == null || !AgentMessage.RECIPE.equals(message.speechAct())
				|| message.subject().isBlank() || message.itemId().isBlank() || message.count() <= 0) {
			return Optional.empty();
		}
		Map<String, Integer> inputs = decodeInputs(message.reason());
		if (inputs.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(new CraftProposal(message.subject(), message.itemId(), message.count(),
				inputs, false));
	}

	public String describe() {
		return recipeId + " -> " + outputId + " x" + outputCount + " from " + inputs;
	}
}
