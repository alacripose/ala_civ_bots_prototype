package dev.ensouled.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import dev.ensouled.EnsouledMod;
import dev.ensouled.domain.WorldState;

/**
 * The training set this world actually uses, built from the evidence its clients produce.
 *
 * <p>The compiled corpus decides what a word may mean. This ledger is the other half: which skill
 * each body exercised, which corpus verb that body's client reported for it, and which utterances a
 * client or a person put into the world. A client result is not accepted as truth about the world —
 * the server still verifies the postcondition — but it is evidence about the mapping between an
 * executable skill and the corpus word the body used for it.
 *
 * <p>The ledger is append-only and world-owned. The read side is a small in-memory count rebuilt
 * from the same rows, so a later decision package can name the verb the clients have actually been
 * reporting instead of a hand-written synonym. A verb that the compiled library does not attest is
 * recorded as evidence but never promoted into the used vocabulary.
 */
public final class TrainingLedger {
	public static final String SCHEMA = "ensouled.training/1";
	private static final int MAX_LOADED_ROWS = 250_000;

	private static final Map<String, Map<String, Integer>> skillVerbs = new LinkedHashMap<>();
	private static final Map<String, Integer> clients = new LinkedHashMap<>();
	private static final Map<String, Integer> sources = new LinkedHashMap<>();
	private static final Map<String, Integer> verbCounts = new LinkedHashMap<>();
	/** Learned noun → (block\titem\tskill) → count. This is the target lexicon, not a table. */
	private static final Map<String, Map<String, Integer>> targets = new LinkedHashMap<>();
	private static final AtomicLong rows = new AtomicLong();
	private static boolean loaded;
	private static boolean loading;

	private TrainingLedger() {
	}

	/** The verb the clients have used for this skill, else the compiled corpus's answer. */
	public static synchronized String spokenVerb(String skillId) {
		ensureLoaded();
		String live = liveVerb(skillId);
		if (!live.isBlank()) {
			return live;
		}
		return VerbLibrary.corpus().spokenVerb(skillId);
	}

	/** The action as a reader could hear it, preferring the verb clients actually reported. */
	public static synchronized String phrase(String skillId) {
		ensureLoaded();
		List<String> words = wordsOf(skillId);
		String live = liveVerb(skillId);
		if (live.isBlank()) {
			return VerbLibrary.corpus().phrase(skillId);
		}
		List<String> out = new ArrayList<>();
		out.add(live);
		for (String word : words) {
			if (!word.equals(live)) {
				out.add(word);
			}
		}
		return String.join(" ", out);
	}

	/** {@code client:<count>} when a client taught this mapping, else the compiled basis. */
	public static synchronized String basis(String skillId) {
		ensureLoaded();
		String live = liveVerb(skillId);
		if (!live.isBlank()) {
			return "client:" + count(skillId, live);
		}
		return VerbLibrary.corpus().basis(skillId);
	}

	/**
	 * A target evidence pair: the block the client actually removed and the item its inventory
	 * actually gained. {@code basis} says whether this was learned or is only a trial hypothesis.
	 */
	public record LearnedTarget(String blockId, String itemId, String skillId, int count, String basis) {
		public LearnedTarget withSkill(String skill) {
			return new LearnedTarget(blockId, itemId, skill, count, basis);
		}
	}

	/** The best target a client has taught for this noun, or null when none is on record. */
	public static synchronized LearnedTarget targetFor(String noun) {
		ensureLoaded();
		String key = normalizeNoun(noun);
		if (key.isBlank()) {
			return null;
		}
		String chosen = null;
		int best = 0;
		Map<String, Integer> exact = targets.get(key);
		if (exact != null) {
			for (Map.Entry<String, Integer> entry : exact.entrySet()) {
				if (entry.getValue() > best) {
					best = entry.getValue();
					chosen = entry.getKey();
				}
			}
		}
		if (chosen == null) {
			List<String> words = nounTokens(key);
			for (Map.Entry<String, Map<String, Integer>> entry : targets.entrySet()) {
				if (!covers(words, nounTokens(entry.getKey()))) {
					continue;
				}
				for (Map.Entry<String, Integer> row : entry.getValue().entrySet()) {
					if (row.getValue() > best) {
						best = row.getValue();
						chosen = row.getKey();
					}
				}
			}
		}
		if (chosen == null) {
			return null;
		}
		String[] parts = chosen.split("\t", 3);
		return new LearnedTarget(parts[0], parts.length > 1 ? parts[1] : "",
				parts.length > 2 ? parts[2] : "gather_block", best, "client:" + best);
	}

	/**
	 * A trial target for a noun no client has taught yet. The world's own visible block ids are the
	 * hypothesis space; the score is evidence to test, not a synonym table. A successful gather
	 * promotes the pair through {@link #learnTarget}; a failure leaves it unlearned.
	 */
	public static synchronized LearnedTarget hypothesis(String noun, List<VisibleBlock> visible) {
		if (visible == null || visible.isEmpty()) {
			return null;
		}
		List<String> words = nounTokens(normalizeNoun(noun));
		if (words.isEmpty()) {
			return null;
		}
		String block = "";
		int best = 0;
		for (VisibleBlock candidate : visible) {
			if (candidate == null || !candidate.lineOfSight() || !candidate.reachable()) {
				continue;
			}
			String id = candidate.blockId() == null ? "" : candidate.blockId()
					.replace("minecraft:", "").replace('_', ' ');
			int score = overlap(words, nounTokens(id));
			if (score > best) {
				best = score;
				block = candidate.blockId();
			}
		}
		if (best == 0 || block.isBlank()) {
			return null;
		}
		return new LearnedTarget(block, "", "gather_block", 0, "hypothesis:" + best);
	}

	/**
	 * Record what a client's successful gather actually removed and gained. The row is evidence; the
	 * learned map is rebuilt from it on the next start, so a target cannot exist only in memory.
	 */
	public static synchronized void learnTarget(String client, String noun, String blockId,
			String itemId, String skillId, boolean accepted, long tick) {
		if (noun == null || noun.isBlank() || blockId == null || blockId.isBlank()) {
			return;
		}
		ensureLoaded();
		JsonObject row = new JsonObject();
		row.addProperty("schema", SCHEMA);
		row.addProperty("source", "target");
		row.addProperty("client", client == null ? "" : client);
		row.addProperty("noun", noun);
		row.addProperty("block_id", blockId);
		row.addProperty("item_id", itemId == null ? "" : itemId);
		row.addProperty("skill", skillId == null ? "" : skillId);
		// The verb is part of the target evidence: a successful gather teaches both the noun's
		// block/item pair and the skill's corpus verb. Without it the ticket stays on the
		// compiled lexicon and a later live proof cannot call the mapping client-trained.
		row.addProperty("verb", spokenVerb(skillId));
		row.addProperty("verb_basis", basis(skillId));
		row.addProperty("accepted", accepted);
		row.addProperty("tick", tick);
		record(row);
	}

	/** One framed utterance, whether it came from chat, a wish or a being's own client. */
	public static synchronized void frame(String source, String actor, VerbFrame frame) {
		frame(source, actor, frame, Map.of());
	}

	/**
	 * One framed utterance plus the identity its producer keys it on (a wish id, for a wish). The
	 * identity is written on the training row so a reader can resolve the row from the ticket rather
	 * than by choosing the newest row of the same kind.
	 */
	public static synchronized void frame(String source, String actor, VerbFrame frame,
			Map<String, String> identity) {
		if (frame == null) {
			return;
		}
		ensureLoaded();
		JsonObject row = new JsonObject();
		row.addProperty("schema", SCHEMA);
		row.addProperty("source", source == null ? "utterance" : source);
		row.addProperty("actor", actor == null ? "" : actor);
		row.addProperty("frame_id", frame.frameId());
		row.addProperty("tick", frame.tick());
		row.addProperty("utterance", frame.utterance());
		row.addProperty("verb", frame.verb());
		row.addProperty("verb_state", frame.verbState().name().toLowerCase(Locale.ROOT));
		row.addProperty("object_kind", frame.objectKind());
		row.addProperty("object_count", frame.objectCount());
		row.addProperty("claim_shape", frame.claimShape());
		row.addProperty("attested", Lexicon.corpus().attests(frame.verb()));
		row.addProperty("accepted", frame.verbState() != VerbFrame.State.UNKNOWN);
		if (identity != null) {
			identity.forEach(row::addProperty);
		}
		record(row);
	}

	/**
	 * One client's result row, including the exact decision the frame carried. Only a successful
	 * frame whose verb the corpus attests teaches a skill→verb mapping; everything else is retained
	 * as evidence and counted as a refusal.
	 */
	public static synchronized void clientResult(String client, JsonObject result) {
		if (result == null) {
			return;
		}
		ensureLoaded();
		JsonObject facts = result.has("facts") && result.get("facts").isJsonObject()
				? result.getAsJsonObject("facts") : new JsonObject();
		JsonObject axis = result.has("axis") && result.get("axis").isJsonObject()
				? result.getAsJsonObject("axis") : new JsonObject();
		String decision = text(facts, "decision", text(axis, "decision", ""));
		String skill = text(facts, "skill", text(axis, "skill", ""));
		String verb = text(facts, "verb", text(axis, "verb", ""));
		String basis = text(facts, "verb_basis", text(axis, "verb_basis", ""));
		String status = text(result, "status", "FAILED");
		boolean attested = VerbLibrary.corpus().isVerb(verb);
		boolean accepted = "SUCCESS".equals(status) && !decision.isBlank() && !skill.isBlank()
				&& attested;

		JsonObject row = new JsonObject();
		row.addProperty("schema", SCHEMA);
		row.addProperty("source", "client");
		row.addProperty("client", client == null ? "" : client);
		row.addProperty("command", text(result, "id", ""));
		row.addProperty("decision", decision);
		row.addProperty("skill", skill);
		row.addProperty("verb", verb);
		row.addProperty("verb_basis", basis);
		// The target is part of the action, not scenery in `detail`. If the client carried one,
		// write it as typed data so the probe can compare the result with the decision package.
		JsonObject target = facts.has("target") && facts.get("target").isJsonObject()
				? facts.getAsJsonObject("target")
				: axis.has("target") && axis.get("target").isJsonObject()
						? axis.getAsJsonObject("target") : null;
		if (target != null && target.has("x") && target.has("y") && target.has("z")) {
			row.add("target", target.deepCopy());
		}
		String targetBlock = text(facts, "target_block", text(axis, "target_block", ""));
		boolean targetContract = (facts.has("target_contract") && facts.get("target_contract").isJsonPrimitive())
				|| (axis.has("target_contract") && axis.get("target_contract").isJsonPrimitive());
		// The contract names the target block even when the skill's target is a point rather than
		// a block: an empty value is evidence that the package had no block, not an omitted field.
		if (!targetBlock.isBlank() || targetContract) {
			row.addProperty("target_block", targetBlock);
		}
		// Rows written after the target contract carry this marker; rows without it are
		// retained as pre-contract evidence instead of being read as a current pass.
		if (facts.has("target_contract") && facts.get("target_contract").isJsonPrimitive()) {
			row.add("target_contract", facts.get("target_contract").deepCopy());
		} else if (axis.has("target_contract") && axis.get("target_contract").isJsonPrimitive()) {
			row.add("target_contract", axis.get("target_contract").deepCopy());
		}
		row.addProperty("status", status);
		row.addProperty("attested", attested);
		row.addProperty("accepted", accepted);
		row.addProperty("detail", text(result, "detail", ""));
		record(row);
	}

	/** A reader-facing snapshot: what the training set contains and which clients contributed. */
	public static synchronized JsonObject summary() {
		ensureLoaded();
		JsonObject out = new JsonObject();
		out.addProperty("schema", SCHEMA + "/summary");
		out.addProperty("rows", rows.get());
		out.addProperty("source", source());
		JsonObject bySource = new JsonObject();
		sources.forEach(bySource::addProperty);
		out.add("sources", bySource);
		JsonObject byClient = new JsonObject();
		clients.forEach(byClient::addProperty);
		out.add("clients", byClient);
		JsonObject skills = new JsonObject();
		for (Map.Entry<String, Map<String, Integer>> entry : skillVerbs.entrySet()) {
			JsonObject verbs = new JsonObject();
			entry.getValue().forEach(verbs::addProperty);
			skills.add(entry.getKey(), verbs);
		}
		out.add("skills", skills);
		JsonObject verbs = new JsonObject();
		verbCounts.forEach(verbs::addProperty);
		out.add("verbs", verbs);
		JsonObject learnedTargets = new JsonObject();
		for (Map.Entry<String, Map<String, Integer>> entry : targets.entrySet()) {
			JsonObject rows = new JsonObject();
			entry.getValue().forEach(rows::addProperty);
			learnedTargets.add(entry.getKey(), rows);
		}
		out.add("targets", learnedTargets);
		return out;
	}

	public static synchronized String source() {
		Path path = file();
		return path == null ? "(no world)" : path.toString();
	}

	private static String liveVerb(String skillId) {
		Map<String, Integer> counts = skillVerbs.get(skillId);
		if (counts == null || counts.isEmpty()) {
			return "";
		}
		String best = "";
		int bestCount = 0;
		for (Map.Entry<String, Integer> entry : counts.entrySet()) {
			if (entry.getValue() > bestCount && VerbLibrary.corpus().isVerb(entry.getKey())) {
				best = entry.getKey();
				bestCount = entry.getValue();
			}
		}
		return best;
	}

	private static int count(String skillId, String verb) {
		return skillVerbs.getOrDefault(skillId, Map.of()).getOrDefault(verb, 0);
	}

	private static void record(JsonObject row) {
		rows.incrementAndGet();
		sources.merge(text(row, "source", "unknown"), 1, Integer::sum);
		String client = text(row, "client", "");
		if (!client.isBlank()) {
			clients.merge(client, 1, Integer::sum);
		}
		String verb = text(row, "verb", "");
		if (!verb.isBlank()) {
			verbCounts.merge(verb, 1, Integer::sum);
		}
		if (row.has("accepted") && row.get("accepted").isJsonPrimitive()
				&& row.get("accepted").getAsBoolean()) {
			String skill = text(row, "skill", "");
			if (!skill.isBlank() && !verb.isBlank()) {
				skillVerbs.computeIfAbsent(skill, key -> new LinkedHashMap<>()).merge(verb, 1, Integer::sum);
			}
			if ("target".equals(text(row, "source", ""))) {
				rememberTarget(row);
			}
		}
		if (!row.has("row_id")) {
			row.addProperty("row_id", "training:" + UUID.randomUUID());
		}
		append(row);
		// The file is the local, durable append log; the store is the shared projection. Project
		// every row as it is learned so a Mongo-backed reader sees the same training set. If the
		// store is down the file still holds the row; the next mount replays it.
		dev.ensouled.surface.SurfaceStream stream = dev.ensouled.surface.SurfaceStream.get();
		if (stream != null) {
			try {
				stream.training(row);
			} catch (RuntimeException failed) {
				EnsouledMod.LOG.warn("[ensouled] training row was not projected to the store: {}",
						failed.getMessage());
			}
		}
	}

	private static void append(JsonObject row) {
		Path path = file();
		if (path == null) {
			return;
		}
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, row + "\n", StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException failed) {
			EnsouledMod.LOG.warn("[ensouled] training row could not be written: {}", failed.getMessage());
		}
	}

	private static Path file() {
		WorldState world = WorldState.get();
		return world == null ? null : world.directory().resolve("training.jsonl");
	}

	/** Rebuild counts from the append-only rows once, so a restart keeps what the clients taught. */
	private static void ensureLoaded() {
		if (loaded || loading) {
			return;
		}
		Path path = file();
		if (path == null) {
			// No world yet. A later call can load it; the compiled corpus remains the fallback.
			return;
		}
		loading = true;
		try {
			if (Files.isRegularFile(path)) {
				List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
				int from = Math.max(0, lines.size() - MAX_LOADED_ROWS);
				for (int i = from; i < lines.size(); i++) {
					String line = lines.get(i);
					if (line.isBlank()) {
						continue;
					}
					try {
						JsonObject row = JsonParser.parseString(line).getAsJsonObject();
						rows.incrementAndGet();
						sources.merge(text(row, "source", "unknown"), 1, Integer::sum);
						String client = text(row, "client", "");
						if (!client.isBlank()) {
							clients.merge(client, 1, Integer::sum);
						}
						String verb = text(row, "verb", "");
						if (!verb.isBlank()) {
							verbCounts.merge(verb, 1, Integer::sum);
						}
						if (row.has("accepted") && row.get("accepted").isJsonPrimitive()
								&& row.get("accepted").getAsBoolean()) {
							String skill = text(row, "skill", "");
							if (!skill.isBlank() && !verb.isBlank()) {
								skillVerbs.computeIfAbsent(skill, key -> new LinkedHashMap<>())
										.merge(verb, 1, Integer::sum);
							}
							if ("target".equals(text(row, "source", ""))) {
								rememberTarget(row);
							}
						}
					} catch (RuntimeException malformed) {
						// A partial trailing row is not a training fact.
					}
				}
			}
			loaded = true;
		} catch (IOException unreadable) {
			EnsouledMod.LOG.warn("[ensouled] training ledger could not be read: {}", unreadable.getMessage());
			loaded = true;
		} finally {
			loading = false;
		}
	}

	private static void rememberTarget(JsonObject row) {
		String noun = normalizeNoun(text(row, "noun", ""));
		String block = text(row, "block_id", "");
		String item = text(row, "item_id", "");
		String skill = text(row, "skill", "gather_block");
		if (noun.isBlank() || block.isBlank()) {
			return;
		}
		targets.computeIfAbsent(noun, key -> new LinkedHashMap<>())
				.merge(block + "\t" + item + "\t" + skill, 1, Integer::sum);
	}

	private static String normalizeNoun(String noun) {
		List<String> words = nounTokens(noun);
		return String.join(" ", words);
	}

	private static List<String> nounTokens(String text) {
		List<String> out = new ArrayList<>();
		if (text == null) {
			return out;
		}
		for (String word : text.toLowerCase(Locale.ROOT).split("[^a-z]+")) {
			if (!word.isBlank()) {
				out.add(word);
			}
		}
		return out;
	}

	private static int overlap(List<String> left, List<String> right) {
		int score = 0;
		for (String word : left) {
			String stem = singular(word);
			for (String other : right) {
				if (stem.equals(singular(other))) {
					score++;
					break;
				}
			}
		}
		return score;
	}

	private static boolean covers(List<String> wanted, List<String> learned) {
		if (wanted.isEmpty() || learned.isEmpty()) {
			return false;
		}
		for (String word : wanted) {
			if (!learned.contains(word)) {
				return false;
			}
		}
		return true;
	}

	private static String singular(String word) {
		return word.endsWith("s") && word.length() > 3 ? word.substring(0, word.length() - 1) : word;
	}

	private static String text(JsonObject row, String key, String fallback) {
		if (row == null || !row.has(key) || row.get(key).isJsonNull()) {
			return fallback;
		}
		JsonElement value = row.get(key);
		return value.isJsonPrimitive() ? value.getAsString() : fallback;
	}

	private static List<String> wordsOf(String skillId) {
		List<String> out = new ArrayList<>();
		if (skillId == null) {
			return out;
		}
		for (String part : skillId.toLowerCase(Locale.ROOT).split("[^a-z]+")) {
			if (!part.isBlank()) {
				out.add(part);
			}
		}
		return out;
	}
}
