package dev.ensouled.work;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import dev.ensouled.core.BlockIds;
import dev.ensouled.core.InventorySlot;
import dev.ensouled.core.WorldView;

/**
 * What a commitment owes, in the world's own terms: a kind of thing and how many of it.
 *
 * <p>The legacy {@link Kind} names are a compatibility table for rows written before the target
 * learner existed and for the old parser tests. A wish read from a streamed frame is a
 * {@link Kind#CUSTOM} deliverable: its noun is the frame's object words, and its block/item/skill
 * come from {@link dev.ensouled.core.TrainingLedger}, never from a noun table in this class.
 */
public record Deliverable(Kind kind, int count, String noun, String blockId, String itemId,
		String skillId, boolean build) {

	/** The legacy kinds, kept so old persisted commitments still load. */
	public enum Kind {
		LOGS("log", "logs", "wood", "oak", "spruce", "birch"),
		PLANKS("plank", "planks"),
		BREAD("bread", "bread"),
		APPLE("apple", "apples"),
		DIRT("dirt", "dirt"),
		STONE("stone", "stone", "cobblestone", "rock", "rocks"),
		/** A target learned or hypothesised from a streamed frame. */
		CUSTOM("thing", "things");

		private final String singular;
		private final String plural;
		private final List<String> nouns;

		Kind(String singular, String plural, String... aliases) {
			this.singular = singular;
			this.plural = plural;
			List<String> words = new java.util.ArrayList<>();
			words.add(singular);
			words.add(plural);
			words.addAll(List.of(aliases));
			this.nouns = List.copyOf(words);
		}

		public List<String> nouns() {
			return nouns;
		}

		/** The world's word for one of them, and for more than one: "log" and "logs". */
		public String noun(boolean many) {
			return many ? plural : singular;
		}

		/** Whether this slot of the body's own inventory counts towards this legacy kind. */
		public boolean matches(String itemId) {
			if (itemId == null) {
				return false;
			}
			return switch (this) {
				case LOGS -> BlockIds.isNaturalLog(itemId);
				case PLANKS -> itemId.endsWith("_planks");
				case BREAD -> itemId.equals("minecraft:bread");
				case APPLE -> itemId.equals("minecraft:apple");
				case DIRT -> itemId.equals("minecraft:dirt");
				case STONE -> itemId.equals("minecraft:stone") || itemId.equals("minecraft:cobblestone");
				case CUSTOM -> false;
			};
		}
	}

	private static final Map<String, Kind> ALIASES = buildAliases();

	private static Map<String, Kind> buildAliases() {
		Map<String, Kind> aliases = new java.util.LinkedHashMap<>();
		for (Kind kind : Kind.values()) {
			if (kind == Kind.CUSTOM) {
				continue;
			}
			for (String noun : kind.nouns()) {
				aliases.put(noun, kind);
			}
		}
		return Map.copyOf(aliases);
	}

	public Deliverable {
		kind = kind == null ? Kind.CUSTOM : kind;
		noun = noun == null || noun.isBlank()
				? (kind == Kind.CUSTOM ? "thing" : kind.noun(count != 1)) : noun.strip();
		blockId = blockId == null ? "" : blockId;
		itemId = itemId == null ? "" : itemId;
		skillId = skillId == null || skillId.isBlank() ? legacySkill(kind) : skillId;
	}

	/** Legacy construction: the same values the old parser produced. */
	public Deliverable(Kind kind, int count) {
		this(kind, count, kind == Kind.CUSTOM ? "thing" : kind.noun(count != 1), "", "",
				legacySkill(kind), false);
	}

	public boolean dynamic() {
		return kind == Kind.CUSTOM;
	}

	/** Whether this inventory slot is the thing owed. A dynamic target uses its learned item id. */
	public boolean matches(String itemId) {
		if (!dynamic()) {
			return kind.matches(itemId);
		}
		return this.itemId != null && !this.itemId.isBlank() && this.itemId.equals(itemId);
	}

	/** Whether this visible block is the thing the plan needs to see. */
	public boolean blockMatches(String blockId) {
		if (!dynamic()) {
			return kind.matches(blockId);
		}
		return this.blockId != null && !this.blockId.isBlank() && this.blockId.equals(blockId);
	}

	/** How many of this kind the body is carrying, counted from its own inventory. */
	public int held(WorldView view) {
		if (view == null) {
			return 0;
		}
		int total = 0;
		for (InventorySlot slot : view.inventory()) {
			if (slot.count() > 0 && matches(slot.itemId())) {
				total += slot.count();
			}
		}
		return total;
	}

	/** The checkable condition itself. */
	public boolean met(WorldView view) {
		return held(view) >= count;
	}

	/** The world's word for what was asked for, singular or plural. */
	public String words() {
		return noun;
	}

	/** What the condition says, for a record a reader can check against an inventory. */
	public String condition() {
		return noun + " held >= " + count;
	}

	public Deliverable withBuild(boolean next) {
		return new Deliverable(kind, count, noun, blockId, itemId, skillId, next);
	}

	public Deliverable withTargets(String nextBlock, String nextItem, String nextSkill) {
		return new Deliverable(kind, count, noun,
				nextBlock == null || nextBlock.isBlank() ? blockId : nextBlock,
				nextItem == null || nextItem.isBlank() ? itemId : nextItem,
				nextSkill == null || nextSkill.isBlank() ? skillId : nextSkill, build);
	}

	/** A learned or hypothesised target: the only constructor a new wish uses. */
	public static Deliverable learned(String noun, int count, String blockId, String itemId,
			String skillId) {
		return new Deliverable(Kind.CUSTOM, count, noun, blockId, itemId, skillId, false);
	}

	/**
	 * Read a legacy deliverable out of an utterance. New wishes do not use this: they use the frame
	 * the corpus parser produced. It remains for old rows and for the declared compatibility tests.
	 */
	public static Optional<Deliverable> parse(String text) {
		if (text == null || text.isBlank()) {
			return Optional.empty();
		}
		Kind kind = null;
		int count = 0;
		for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z0-9']+")) {
			if (token.isEmpty()) {
				continue;
			}
			if (token.chars().allMatch(Character::isDigit)) {
				if (count == 0) {
					try {
						count = Integer.parseInt(token);
					} catch (NumberFormatException tooLarge) {
						return Optional.empty();
					}
				}
				continue;
			}
			if (kind == null) {
				kind = ALIASES.get(token);
			}
		}
		if (kind == null || count < 1) {
			return Optional.empty();
		}
		return Optional.of(new Deliverable(kind, count));
	}

	/**
	 * Whether the words ask for construction rather than gathering. A build wish spends stock the
	 * being already carries, so it is not answered `already-held`.
	 */
	public static boolean builds(String text) {
		if (text == null) {
			return false;
		}
		for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z0-9']+")) {
			if (token.equals("build") || token.equals("builds") || token.equals("place")
					|| token.equals("raise") || token.equals("wall")) {
				return true;
			}
		}
		return false;
	}

	/**
	 * The legacy kind an utterance names, whether or not it says how many. Used only by the old
	 * compatibility path and its tests.
	 */
	public static Optional<Kind> named(String text) {
		if (text == null) {
			return Optional.empty();
		}
		for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z0-9']+")) {
			Kind kind = ALIASES.get(token);
			if (kind != null) {
				return Optional.of(kind);
			}
		}
		return Optional.empty();
	}

	private static String legacySkill(Kind kind) {
		return switch (kind) {
			case LOGS -> "harvest_tree";
			case PLANKS, BREAD, APPLE, DIRT, STONE, CUSTOM -> "gather_block";
		};
	}
}
