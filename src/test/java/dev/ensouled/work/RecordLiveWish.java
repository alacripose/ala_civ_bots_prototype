package dev.ensouled.work;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import dev.ensouled.core.EntityStimulus;
import dev.ensouled.core.FrameLedger;
import dev.ensouled.core.InventorySlot;
import dev.ensouled.core.NeedsState;
import dev.ensouled.core.Vec3i;
import dev.ensouled.core.VisibleBlock;
import dev.ensouled.core.WorldView;
import dev.ensouled.domain.WorldIdentity;
import dev.ensouled.domain.WorldState;

/**
 * One-shot live proof producer, never part of the ordinary test suite.
 *
 * <p>It opens the real world's {@code domain.json}, frames a wish through the real
 * {@link FrameLedger}, then calls {@link WorkLedger#offer} exactly as the wish pipeline does. The
 * resulting ticket is written to the live {@code work.json}; the compile-time proof re-reads it.
 * This class writes live state, so it is only invoked explicitly by the {@code recordLiveWish}
 * Gradle task, never by {@code build}.
 */
public final class RecordLiveWish {
	private RecordLiveWish() {
	}

	public static void main(String[] args) throws Exception {
		Path worldDir = Path.of(args.length > 0 ? args[0] : "run/world");
		Path ensouled = worldDir.resolve("ensouled");
		Method at = WorldState.class.getDeclaredMethod("at", Path.class, WorldIdentity.class);
		at.setAccessible(true);
		WorldIdentity identity = new WorldIdentity("world:live-proof", 0L, WorldIdentity.SCHEMA, 0L, 0L);
		WorldState state = (WorldState) at.invoke(null, ensouled.resolve("domain.json"), identity);
		WorkLedger work = WorkLedger.at(ensouled.resolve("work.json"));
		long tick = System.currentTimeMillis() / 50L;
		String wishId = "wish:live-proof-" + java.util.UUID.randomUUID().toString().substring(0, 8);
		String text = "bring me 4 oak logs";
		var frame = FrameLedger.recordWish(wishId, "pipeline", text, tick);
		WorkLedger.Answer answer = work.offer("agent:ash-live-proof", "Ash", wishId,
				text, tick, new EmptyView(tick));
		Ticket ticket = work.activeTicket("agent:ash-live-proof").orElseThrow();
		System.out.println("wish-proof producer=pipeline-ledger-calls (not a client submission)"
				+ " opened=" + answer.opened() + " world=" + state.world().worldId()
				+ " tick=" + tick + " wish=" + wishId
				+ " frame=" + (frame == null ? "" : frame.frameId())
				+ " ticket=" + ticket.ticketId() + " wish_id=" + ticket.wishId()
				+ " state=" + ticket.state()
				+ " verb=" + ticket.verb() + " basis=" + ticket.verbBasis()
				+ " action=" + dev.ensouled.core.VerbLibrary.corpus().phrase("harvest_tree"));
	}

	private record EmptyView(long tick) implements WorldView {
		@Override
		public Vec3i bodyPos() {
			return new Vec3i(0, 64, 0);
		}

		@Override
		public String dimensionId() {
			return "minecraft:overworld";
		}

		@Override
		public NeedsState needs() {
			return NeedsState.healthy();
		}

		@Override
		public List<VisibleBlock> visibleBlocks(int radius) {
			return List.of();
		}

		@Override
		public Optional<VisibleBlock> blockAt(Vec3i pos) {
			return Optional.empty();
		}

		@Override
		public boolean canReach(Vec3i pos) {
			return false;
		}

		@Override
		public boolean isStandable(Vec3i pos) {
			return false;
		}

		@Override
		public Optional<Vec3i> nearestStandingNear(Vec3i target, int radius) {
			return Optional.empty();
		}

		@Override
		public List<InventorySlot> inventory() {
			return List.of();
		}

		@Override
		public int countItem(String itemId) {
			return 0;
		}

		@Override
		public List<EntityStimulus> entities(int radius) {
			return List.of();
		}

		@Override
		public Vec3i perceptionAnchor() {
			return bodyPos();
		}
	}
}
