package dev.ensouled.core;

import java.util.LinkedHashMap;

import com.google.gson.JsonObject;

import dev.ensouled.EnsouledMod;
import dev.ensouled.domain.Encounter;
import dev.ensouled.domain.WorldState;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Where a classified utterance becomes evidence. One row per frame, appended as it happens, stamped
 * with the world and the encounter it belongs to so a reader can tell two exchanges apart.
 *
 * <p>This is the caller the parser was missing. It classifies; it never speaks, decides or acts —
 * a frame is a reading of something somebody actually said.
 *
 * <p>An encounter is a short segment (§A7) and is deliberately not persisted: it is closed by silence
 * rather than by a write, so a crash loses the grouping and not the content.
 */
public final class FrameLedger {
	/** How long a conversation stays open without a line, in ticks. */
	private static final long ENCOUNTER_QUIET_TICKS = 400;
	/** Rows are bounded per world so a long session cannot fill the disk with readings. */
	private static final long MAX_ROWS = 20_000;

	private static final AtomicLong SEQUENCE = new AtomicLong();
	/** Wish frames are kept by the id the ticket is opened against, not by recency. */
	private static final java.util.Map<String, VerbFrame> WISH_FRAMES = new LinkedHashMap<>();
	private static final int MAX_WISH_FRAMES = 512;
	private static Encounter encounter;
	private static long lastTick = Long.MIN_VALUE;
	private static long rows;
	private static boolean full;

	private FrameLedger() {
	}

	/** Classify one utterance and record it. Returns the frame, or null when there is nothing to read. */
	public static VerbFrame record(String source, String actor, String text, long tick) {
		return record(source, actor, text, tick, Map.of());
	}

	/**
	 * Classify a wish and record it under the wish's own identity. A wish is the one utterance whose
	 * ticket is opened later, so the frame has to carry the id the ticket's purpose carries: without
	 * it a reader can only guess which of several wish frames belongs to the ticket.
	 */
	public static VerbFrame recordWish(String wishId, String actor, String text, long tick) {
		VerbFrame frame = record("wish", actor, text, tick,
				Map.of("wish_id", wishId == null ? "" : wishId));
		if (frame != null && wishId != null && !wishId.isBlank()) {
			synchronized (WISH_FRAMES) {
				WISH_FRAMES.put(wishId, frame);
				while (WISH_FRAMES.size() > MAX_WISH_FRAMES) {
					WISH_FRAMES.remove(WISH_FRAMES.keySet().iterator().next());
				}
			}
		}
		return frame;
	}

	/** The frame the wish was read as, or null when the wish never reached the parser. */
	public static VerbFrame wishFrame(String wishId) {
		if (wishId == null || wishId.isBlank()) {
			return null;
		}
		synchronized (WISH_FRAMES) {
			return WISH_FRAMES.get(wishId);
		}
	}

	/** Record one utterance with the identity its producer keys it on, as row properties. */
	public static VerbFrame record(String source, String actor, String text, long tick,
			Map<String, String> identity) {
		WorldState world = WorldState.get();
		if (world == null || text == null || text.isBlank()) {
			return null;
		}
		VerbFrame frame = FrameParser.parse(tick, source, actor, text, (int) SEQUENCE.incrementAndGet());
		if (full) {
			return frame;
		}
		Encounter open = encounter(tick, actor == null || actor.isBlank() ? "unknown" : actor);
		// Every framed utterance is training evidence, whether it is spoken by a person, put to a
		// being as a wish, or said by a being's own client. The training ledger is separate from the
		// capped frame file, so the mapping does not disappear when the reading log is full.
		TrainingLedger.frame(source, actor, frame, identity);
		JsonObject row = frame.json();
		if (identity != null) {
			identity.forEach(row::addProperty);
		}
		row.addProperty("world_id", world.world().worldId());
		row.addProperty("encounter_id", open.encounterId());
		row.addProperty("shape_basis", FrameParser.shapeBasis(text, frame.claimShape()));
		row.addProperty("verb_basis", FrameParser.verbBasis(frame.verb()));
		append(row);
		return frame;
	}

	/** The current encounter, opened on first use and replaced after a quiet stretch. */
	private static Encounter encounter(long tick, String actor) {
		if (encounter == null || tick - lastTick > ENCOUNTER_QUIET_TICKS) {
			WorldState world = WorldState.get();
			encounter = new Encounter("encounter:" + java.util.UUID.randomUUID(),
					world == null ? "" : world.world().worldId(), java.util.List.of(actor), tick);
		} else {
			encounter = encounter.with(actor);
		}
		lastTick = tick;
		return encounter;
	}

	/**
	 * Where the rows go. The world owns this path: a relative one resolves against whatever directory
	 * the server was started in, which put an earlier run's rows in {@code run/run/world/...} while the
	 * reader looked somewhere else.
	 */
	public static Path file() {
		WorldState world = WorldState.get();
		if (world == null) {
			return Path.of("frames.jsonl");
		}
		return world.directory().resolve("frames.jsonl");
	}

	public static String describe() {
		return "frames " + file() + " rows=" + rows + (full ? " (full: further frames are classified but not written)" : "");
	}

	private static synchronized void append(JsonObject row) {
		if (rows >= MAX_ROWS) {
			full = true;
			EnsouledMod.LOG.warn("[ensouled] frame ledger reached {} rows; classification continues unrecorded", MAX_ROWS);
			return;
		}
		try {
			Path path = file();
			Files.createDirectories(path.getParent());
			Files.writeString(path, row.toString() + "\n", StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
			rows++;
		} catch (IOException failure) {
			EnsouledMod.LOG.warn("[ensouled] frame could not be recorded: {}", failure.getMessage());
		}
	}
}
