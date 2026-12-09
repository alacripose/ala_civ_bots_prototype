package dev.ensouled.skills;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import dev.ensouled.core.InventorySlot;
import dev.ensouled.core.MotorCommand;
import dev.ensouled.core.SkillContext;
import dev.ensouled.core.SkillRoutine;
import dev.ensouled.core.Vec3i;
import dev.ensouled.core.VisibleBlock;

/**
 * gather_block@1 — the generic primitive a noun hypothesis is tried with.
 *
 * <p>It does not know what a word means. It mines the block the learned target names, collects the
 * drop, and reports both the block and the item that actually appeared. That result is the evidence
 * the target learner promotes or rejects; the routine itself never declares a noun understood.
 */
public final class GatherBlockRoutine implements SkillRoutine {
	public static final String ID = "gather_block";

	private Vec3i cursor;
	private int startItems;
	private Map<String, Integer> before = Map.of();

	@Override
	public String skillId() {
		return ID;
	}

	@Override
	public List<String> unmetPreconditions(SkillContext ctx) {
		List<String> missing = new ArrayList<>();
		Optional<VisibleBlock> target = ctx.view().blockAt(ctx.intention().target());
		if (target.isEmpty()) {
			missing.add("target_perceived");
			return missing;
		}
		if (!target.get().reachable()) {
			missing.add("target_reachable");
		}
		String expected = ctx.intention().targetBlockId();
		if (expected != null && !expected.isBlank() && !expected.equals(target.get().blockId())) {
			missing.add("target_block_changed");
		}
		return missing;
	}

	@Override
	public void begin(SkillContext ctx) {
		cursor = ctx.intention().target();
		startItems = ctx.totalItems();
		before = counts(ctx);
	}

	@Override
	public void tick(SkillContext ctx) {
		switch (ctx.step()) {
			case 0 -> approach(ctx);
			case 1 -> orient(ctx);
			case 2 -> mine(ctx);
			case 3 -> collect(ctx);
			default -> verify(ctx);
		}
	}

	private void approach(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		if (ctx.issued()) {
			if (ctx.lastFailed()) {
				ctx.fail("path_invalid", ctx.last().code() + ": " + ctx.last().detail());
				return;
			}
			ctx.advance();
			return;
		}
		Optional<Vec3i> standing = ctx.view().nearestStandingNear(ctx.intention().target(), 3);
		if (standing.isEmpty()) {
			ctx.fail("path_invalid", "no adjacent standing position");
			return;
		}
		ctx.issue(new MotorCommand.MoveTo(standing.get(), 1.5, 400));
	}

	private void orient(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		if (ctx.issued()) {
			ctx.advance();
			return;
		}
		ctx.issue(new MotorCommand.LookAt(cursor, 40));
	}

	private void mine(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		if (ctx.issued()) {
			if (ctx.lastFailed()) {
				ctx.fail("mining_failed", ctx.last().code() + ": " + ctx.last().detail());
				return;
			}
			ctx.advance();
			return;
		}
		Optional<VisibleBlock> next = ctx.view().blockAt(cursor);
		if (next.isEmpty() || !next.get().reachable()) {
			ctx.advance();
			return;
		}
		ctx.issue(new MotorCommand.MineBlock(cursor, next.get().blockId(), 240));
	}

	private void collect(SkillContext ctx) {
		if (!ctx.idle()) {
			return;
		}
		if (ctx.issued()) {
			ctx.advance();
			return;
		}
		ctx.issue(new MotorCommand.CollectDrops(4, 120));
	}

	private void verify(SkillContext ctx) {
		Optional<VisibleBlock> original = ctx.view().blockAt(cursor);
		String expected = ctx.intention().targetBlockId();
		boolean removed = original.isEmpty()
				|| (expected != null && !expected.equals(original.get().blockId()));
		Map<String, Integer> after = counts(ctx);
		String gainedItem = "";
		int gained = 0;
		for (Map.Entry<String, Integer> entry : after.entrySet()) {
			int delta = entry.getValue() - before.getOrDefault(entry.getKey(), 0);
			if (delta > gained) {
				gained = delta;
				gainedItem = entry.getKey();
			}
		}
		int delta = ctx.totalItems() - startItems;
		Map<String, String> facts = new LinkedHashMap<>();
		facts.put("block_id", expected == null ? "" : expected);
		facts.put("item", gainedItem);
		facts.put("item_delta", Integer.toString(gained));
		facts.put("inventory_delta", Integer.toString(delta));
		facts.put("target_removed", Boolean.toString(removed));
		if (!removed) {
			ctx.fail("postcondition_failed", "target block is still present after mining");
			return;
		}
		if (gained <= 0 || delta <= 0) {
			ctx.fail("no_inventory_delta", "block was removed but no drop reached the inventory");
			return;
		}
		ctx.complete("gathered " + gained + " " + gainedItem + " at " + cursor, facts);
	}

	private static Map<String, Integer> counts(SkillContext ctx) {
		Map<String, Integer> out = new LinkedHashMap<>();
		for (InventorySlot slot : ctx.view().inventory()) {
			out.merge(slot.itemId(), slot.count(), Integer::sum);
		}
		return out;
	}
}
