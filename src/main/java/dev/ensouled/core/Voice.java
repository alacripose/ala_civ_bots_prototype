package dev.ensouled.core;

import java.util.List;

/**
 * What this being says out loud, and the one rule for choosing it: a line is about the decision the
 * body is actually carrying, named with the corpus verb the package carries, plus what the body can
 * see in its own inventory. Nothing here searches the corpus for an unrelated sentence that happens
 * to share a word with what was heard.
 *
 * <p>The package is the authority for the act. {@link DecisionRef} carries the exact skill, the
 * induced verb and the gate token; {@link VerbLibrary} supplies the action phrase; {@link Realizer}
 * supplies only attested words. A decision package the body cannot name is reported as unsayable
 * instead of being replaced by prose this project invented.
 */
public final class Voice {

	public static final int MIN_SPEECH_INTERVAL_TICKS = 40;

	/** This tick, as far as choosing a sentence is concerned. */
	public record Occasion(long tick, Affect affect, boolean resting, String intentionId,
			DecisionRef decision) {
	}

	private final AgentIdentity identity;
	private final MindLedger ledger;
	private final SocialSeam social;
	private long lastSpokenTick = Long.MIN_VALUE / 2;

	Voice(AgentIdentity identity, MindLedger ledger, SocialSeam social) {
		this.identity = identity;
		this.ledger = ledger;
		this.social = social;
	}

	public long lastSpokenTick() {
		return lastSpokenTick;
	}

	/** Say a line the being has already chosen; the row records whether a client carried it. */
	public boolean say(String text, long tick) {
		boolean spoken = social.speech().say(identity.agentId(), text);
		ledger.note(tick, identity.agentId(), "", EvidenceKind.SOCIAL, "",
				spoken ? "said" : "speech_unavailable", text);
		if (spoken) {
			lastSpokenTick = tick;
		}
		return spoken;
	}

	/**
	 * Answer what was heard from the being's current decision, not from a bucket of corpus claims.
	 * A person who asks what it is doing gets the act the package says it is doing; a body with no
	 * active decision answers from what it holds.
	 */
	public void answer(Hearing.Heard heard, boolean requestJustRefused, WorldView view,
			Occasion occasion) {
		if (occasion.tick() - lastSpokenTick < MIN_SPEECH_INTERVAL_TICKS) {
			// One answer per breath: a person is not a stream of prompts.
			return;
		}
		DecisionRef decision = occasion.decision();
		String verb = decision == null ? "" : decision.verb();
		String phrase = decision == null ? "" : VerbLibrary.corpus().phrase(decision.skillId());
		Realizer sentence = new Realizer();
		if (requestJustRefused) {
			sentence.word("i").word("will").word("not");
			if (!verb.isBlank()) {
				sentence.word(verb);
				sentence.value(restOf(phrase, verb));
			}
			sentence.word("that");
		} else if (!verb.isBlank()) {
			// The package's verb is the act. "I will harvest." is a claim about the decision, not a
			// sentence chosen for its resemblance to the question.
			sentence.word("i").word("will", "can").word(verb);
			sentence.value(restOf(phrase, verb));
		} else if (occasion.resting()) {
			sentence.word("i").word("rest");
		} else {
			// No decision to report: state the inventory fact the body can actually verify.
			String item = Realizer.worldName(primaryItem(view));
			sentence.word("i").word("have", "hold").value(countItem(view, primaryItem(view)))
					.value(Realizer.many(item, countItem(view, primaryItem(view))))
					.word("and").value(view.needs().food()).word("food");
		}
		if (!sentence.sayable()) {
			ledger.note(occasion.tick(), identity.agentId(), occasion.intentionId(),
					EvidenceKind.SOCIAL, "", "unclassified_prose",
					"the corpus cannot say " + sentence.unsayable() + " for "
							+ (decision == null ? "this state" : decision.skillId()));
			return;
		}
		String text = sentence.sentence();
		ledger.note(occasion.tick(), identity.agentId(), occasion.intentionId(),
				EvidenceKind.DECISION, "", "chose_package",
				(decision == null ? "state" : decision.decisionId() + " skill=" + decision.skillId()
						+ " token=\"" + decision.token() + "\"")
						+ " verb=" + (verb.isBlank() ? "(state)" : verb)
						+ " basis=" + (decision == null ? "state" : decision.verbBasis())
						+ " for " + heard.speakerName());
		say(text, occasion.tick());
	}

	private static String primaryItem(WorldView view) {
		for (InventorySlot slot : view.inventory()) {
			if (slot.count() > 0) {
				return slot.itemId();
			}
		}
		return "nothing";
	}

	private static int countItem(WorldView view, String itemId) {
		int total = 0;
		for (InventorySlot slot : view.inventory()) {
			if (itemId.equals(slot.itemId())) {
				total += slot.count();
			}
		}
		return total;
	}

	/** The object words after the verb, without duplicating the verb itself. */
	private static String restOf(String phrase, String verb) {
		if (phrase == null || phrase.isBlank()) {
			return "";
		}
		if (verb == null || verb.isBlank() || !phrase.startsWith(verb)) {
			return phrase;
		}
		return phrase.substring(verb.length()).strip();
	}

	/** Kept for callers that still ask what a being could say. It never chooses for it. */
	public static List<String> candidateKinds() {
		return List.of("current_decision", "inventory_state", "rest_state");
	}
}
