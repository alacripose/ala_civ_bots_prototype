package dev.ensouled.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Where a resident's name comes from.
 *
 * <p>A being's name is not a string this project picks and it is not a fixed roster. It is a word
 * the prose-logic corpus actually attests, chosen by the being from the digest of its own feeling-
 * wheel reading and its own profile identity. Quotes supply the vocabulary; the being's affect
 * selects where in that vocabulary it lands. A corpus that never says a word cannot name anybody
 * with it, and a name that already belongs to a live or saved life is not reused.
 *
 * <p>No numeric suffix is ever manufactured. If the corpus has no free attested word for this
 * being, the being is not named and the spawn is refused.
 */
public final class ResidentNames {
	private static final Pattern NAME = Pattern.compile("^[a-z][a-z]{2,15}$");
	private static final Set<String> NOT_NAMES = new HashSet<>(List.of(
			"the", "and", "for", "you", "that", "with", "have", "this", "from", "not", "are",
			"was", "but", "his", "her", "they", "will", "would", "there", "their", "what",
			"about", "which", "when", "make", "like", "time", "just", "know", "take", "into",
			"your", "some", "them", "than", "then", "now", "only", "come", "its", "over",
			"also", "back", "after", "could", "any", "these", "most", "such", "other", "many",
			"even", "because", "through", "where", "much", "before", "right", "too", "say",
			"says", "said", "does", "did", "done", "being", "been", "has", "had", "were", "can",
			"may", "might", "must", "shall", "should", "who", "whom", "whose", "why", "how",
			"all", "each", "both", "few", "more", "less", "very", "well", "out", "up", "down",
			"off", "on", "in", "at", "to", "of", "or", "as", "is", "it", "be", "by", "we",
			"he", "she", "i", "a", "an", "my", "me", "our", "us", "here", "those", "him",
			"hers", "ours", "yours", "theirs", "myself", "yourself", "himself", "herself",
			"itself", "ourselves", "yourselves", "themselves", "am", "do", "doing", "having",
			"nor", "so", "yet", "if", "until", "while", "against", "between", "during", "above",
			"below", "again", "further", "once", "same", "own", "no", "knew", "knows", "took",
			"takes", "came", "comes", "saw", "sees", "got", "gets", "went", "goes", "gave",
			"gives", "used", "uses", "found", "finds", "told", "tells", "asked", "asks",
			"worked", "works", "seemed", "seems", "felt", "feels", "tried", "tries", "left",
			"leaves", "called", "calls", "needed", "needs", "became", "becomes", "meant",
			"means", "kept", "keeps", "began", "begins", "showed", "shows", "heard", "hears",
			"played", "plays", "ran", "runs", "moved", "moves", "lived", "lives", "believed",
			"believes", "brought", "brings", "happened", "happens", "wrote", "writes",
			"provided", "provides", "sat", "sits", "stood", "stands", "lost", "loses", "paid",
			"pays", "met", "meets", "included", "includes", "continued", "continues", "sets",
			"learned", "learns", "changed", "changes", "led", "leads", "understood",
			"understands", "watched", "watches", "followed", "follows", "stopped", "stops",
			"created", "creates", "spoke", "speaks", "read", "reads", "spent", "spends", "grew",
			"grows", "opened", "opens", "walked", "walks", "won", "wins", "offered", "offers",
			"remembered", "remembers", "loved", "loves", "considered", "considers", "appeared",
			"appears", "bought", "buys", "waited", "waits", "served", "serves", "died", "dies",
			"sent", "sends", "expected", "expects", "built", "builds", "stayed", "stays", "fell",
			"falls", "cut", "cuts", "reached", "reaches", "killed", "kills", "remained",
			"remains"));

	private static final List<Resident> ALL = load();

	private ResidentNames() {
	}

	/** A name and the corpus word it was made from, with the corpus's own count as provenance. */
	public record Resident(String name, String word, int count) {
		@Override
		public String toString() {
			return name + " <- " + word + " (" + count + ")";
		}
	}

	/** Every corpus-attested name, in a stable order. Never invented, never padded, never numbered. */
	public static List<Resident> defaults() {
		return ALL;
	}

	/**
	 * Let one being choose a name from the corpus using the digest of its own wheel reading and its
	 * own profile id. The digest chooses the starting point; the scan then skips names already live,
	 * reserved, or known to the continuity store.
	 */
	public static Optional<Resident> choose(Affect affect, UUID self, Set<String> unavailable) {
		if (ALL.isEmpty()) {
			return Optional.empty();
		}
		Set<String> taken = new HashSet<>();
		if (unavailable != null) {
			for (String name : unavailable) {
				if (name != null) {
					taken.add(name.toLowerCase(Locale.ROOT));
				}
			}
		}
		Affect wheel = affect == null ? Affect.initial() : affect;
		String seed = wheel.digest() + "|" + (self == null ? "" : self);
		int start = Math.floorMod(seed.hashCode(), ALL.size());
		for (int offset = 0; offset < ALL.size(); offset++) {
			Resident candidate = ALL.get((start + offset) % ALL.size());
			if (!taken.contains(candidate.word())) {
				return Optional.of(candidate);
			}
		}
		return Optional.empty();
	}

	private static List<Resident> load() {
		List<Resident> names = new ArrayList<>();
		for (Map.Entry<String, Integer> row : Lexicon.corpus().words().entrySet()) {
			String word = row.getKey();
			if (!NAME.matcher(word).matches() || NOT_NAMES.contains(word)) {
				continue;
			}
			names.add(new Resident(capitalise(word), word, row.getValue()));
		}
		names.sort(Comparator.comparing(Resident::word));
		return List.copyOf(names);
	}

	private static String capitalise(String word) {
		return word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1);
	}
}
