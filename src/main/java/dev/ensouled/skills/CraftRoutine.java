package dev.ensouled.skills;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.ensouled.core.CraftProposal;
import dev.ensouled.core.MotorCommand;
import dev.ensouled.core.SkillContext;
import dev.ensouled.core.SkillRoutine;

/**
 * craft@1 — attempt a recipe the world's recipe graph offered for this body's inventory, then
 * verify the output and the consumed ingredients from the body's own inventory.
 *
 * <p>The routine receives a recipe id, not an item to make. It does not decide that a log becomes
 * planks or that planks become sticks: {@link dev.ensouled.core.WorldView#craftProposals} asks the
 * game, and {@link dev.ensouled.body.CraftingExecutor} performs the recipe. A successful attempt is
 * recorded as a learned recipe and stated to a nearby mind; a failed attempt is a failed trial and
 * teaches nothing beyond the failure.
 */
public final class CraftRoutine implements SkillRoutine {
	/** The corpus-attested verb this routine speaks; the implementation word "craft" is not a verb here. */
	public static final String ID = "make";

	private CraftProposal proposal;
	private int startOutput;
	private Map<String, Integer> startInputs = Map.of();

	@Override
	public String skillId() {
		return ID;
	}

	@Override
	public List<String> unmetPreconditions(SkillContext ctx) {
		List<String> missing = new ArrayList<>();
		Optional<CraftProposal> available = proposalFor(ctx);
		if (available.isEmpty()) {
			missing.add("recipe_not_available");
			return missing;
		}
		for (Map.Entry<String, Integer> input : available.get().inputs().entrySet()) {
			if (ctx.countItem(input.getKey()) < input.getValue()) {
				missing.add("missing_" + input.getKey());
			}
		}
		return missing;
	}

	@Override
	public void begin(SkillContext ctx) {
		Optional<CraftProposal> available = proposalFor(ctx);
		if (available.isEmpty()) {
			ctx.fail("recipe_not_available", "the recipe is no longer offered by this body's inventory");
			return;
		}
		proposal = available.get();
		startOutput = ctx.countItem(proposal.outputId());
		Map<String, Integer> before = new LinkedHashMap<>();
		for (String item : proposal.inputs().keySet()) {
			before.put(item, ctx.countItem(item));
		}
		startInputs = Map.copyOf(before);
	}

	@Override
	public void tick(SkillContext ctx) {
		switch (ctx.step()) {
			case 0 -> attempt(ctx);
			default -> verify(ctx);
		}
	}

	private void attempt(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		if (ctx.issued()) {
			if (ctx.lastFailed()) {
				ctx.fail("craft_failed", ctx.last().code() + ": " + ctx.last().detail());
				return;
			}
			ctx.advance();
			return;
		}
		ctx.issue(new MotorCommand.Craft(proposal.recipeId(), 80));
	}

	private void verify(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		int outputNow = ctx.countItem(proposal.outputId());
		boolean inputsConsumed = true;
		for (Map.Entry<String, Integer> input : proposal.inputs().entrySet()) {
			int before = startInputs.getOrDefault(input.getKey(), 0);
			if (ctx.countItem(input.getKey()) > before - input.getValue()) {
				inputsConsumed = false;
				break;
			}
		}
		Map<String, String> facts = new LinkedHashMap<>();
		facts.put("recipe", proposal.recipeId());
		facts.put("output", proposal.outputId());
		facts.put("output_before", Integer.toString(startOutput));
		facts.put("output_after", Integer.toString(outputNow));
		facts.put("inputs", proposal.inputs().toString());
		if (outputNow < startOutput + proposal.outputCount()) {
			ctx.fail("no_output_delta", "inventory gained no " + proposal.outputId()
					+ " after " + proposal.recipeId());
			return;
		}
		if (!inputsConsumed) {
			ctx.fail("ingredients_not_consumed", "the output appeared but the ingredients did not fall");
			return;
		}
		ctx.learnedRecipe(proposal);
		ctx.complete("crafted " + proposal.outputId() + " x" + proposal.outputCount()
				+ " from " + proposal.recipeId(), facts);
	}

	/** The proposal this intention names, re-read from the game rather than remembered as a fact. */
	private Optional<CraftProposal> proposalFor(SkillContext ctx) {
		String wanted = ctx.intention().targetBlockId();
		if (wanted == null || wanted.isBlank()) {
			return Optional.empty();
		}
		return ctx.view().craftProposals(java.util.Set.of(), 64).stream()
				.filter(candidate -> candidate.recipeId().equals(wanted))
				.findFirst();
	}
}
