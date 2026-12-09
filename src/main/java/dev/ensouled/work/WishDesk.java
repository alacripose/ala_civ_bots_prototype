package dev.ensouled.work;

import dev.ensouled.core.AgentIdentity;
import dev.ensouled.core.EpisodeKind;
import dev.ensouled.core.EvidenceKind;
import dev.ensouled.core.MindLedger;
import dev.ensouled.core.StreamNotices;
import dev.ensouled.core.Vec3i;
import dev.ensouled.core.Wishes;
import dev.ensouled.core.WorldView;

/**
 * A wish put to one being, and what it makes of it.
 *
 * <p>A wish is not dictation. When it asks for a sentence, the being refuses on the record: words are
 * its own, and a line chosen by an operator and emitted as this being would be the operator talking.
 * A wish that names something is taken as a consideration — noted in its own trail, with its own
 * answer on its stream — and what it then does about it stays the being's decision. A wish that is
 * ambiguous is clarified, never guessed (addendum E.4).
 */
public final class WishDesk {

	/** A being takes up at most one wish at a time, so a queue cannot trample the work in flight. */
	private static final int WISH_INTERVAL_TICKS = 100;

	private final AgentIdentity identity;
	private final MindLedger ledger;
	private long lastWishTick;

	public WishDesk(AgentIdentity identity, MindLedger ledger) {
		this.identity = identity;
		this.ledger = ledger;
	}

	public void tick(WorldView view, long tick, String intentionId) {
		if (tick - lastWishTick < WISH_INTERVAL_TICKS) {
			return;
		}
		Wishes.Wish wish = Wishes.take(identity.agentId());
		if (wish == null) {
			return;
		}
		lastWishTick = tick;
		WishReading reading = WishReading.of(wish.text());
		if (reading.shape() == WishReading.Shape.DICTATION) {
			ledger.note(tick, identity.agentId(), intentionId, EvidenceKind.SOCIAL, "", "wish_refused",
					wish.id() + ": " + wish.text() + " — it asked for my words");
			StreamNotices.refuse(identity.agentId(), "wish " + wish.id(), "wish-dictation",
					"words are mine to choose; a wish may ask for a thing, not for a sentence");
			return;
		}
		WorkLedger work = WorkLedger.get();
		if (work == null) {
			// Without a world there is nothing a being can owe, so the wish stays what it was: a
			// thing it has in mind and nothing more.
			StreamNotices.noted(identity.agentId(), "wish " + wish.id(), "wish-noted",
					"I have it in mind; what I do about it is mine");
			return;
		}
		// A question about what it is doing is answered from what it owes. When there is nothing to
		// answer from, the wish is read as a request again rather than dropped.
		if (reading.shape() == WishReading.Shape.QUESTION_ABOUT_WORK && answerFromWork(work, wish, tick,
				intentionId)) {
			return;
		}
		WorkLedger.Answer answer = work.offer(identity.agentId(), identity.displayName(), wish.id(),
				wish.text(), tick, view);
		ledger.note(tick, identity.agentId(), intentionId, EvidenceKind.SOCIAL, "",
				answer.opened() ? "wish_taken_up" : "wish_" + answer.code(),
				wish.id() + ": " + wish.text() + " — " + answer.why());
		if ("wish-aspiration".equals(answer.code())) {
			// Nothing in this world can supply the thing yet. The wish is not refused: it becomes
			// an episode the dreaming loop can take up, with the words exactly as they were said.
			ledger.remember(tick, EpisodeKind.DREAM,
					"wish held as aspiration: " + wish.text(),
					view == null ? new Vec3i(0, 64, 0) : view.bodyPos(),
					"wish-aspiration", answer.words());
			StreamNotices.noted(identity.agentId(), "wish " + wish.id(), "wish-held-in-mind",
					"I have it in mind; I have no way to bring " + answer.words() + " yet");
			return;
		}
		if (answer.opened()) {
			// The work is on the record. Do not synthesize an acknowledgment before the being
			// has chosen an action: the package-backed execution is the answer, and a sentence
			// invented here would be a second, unrelated decision.
			return;
		}
		// The operator asked through the stream, so the missing half is named there. This is
		// not a line put into chat by a second decision layer.
		String code = "wish-no-count".equals(answer.code())
				? "wish-needs-count" : "wish-needs-thing";
		StreamNotices.noted(identity.agentId(), "wish " + wish.id(), code, answer.why());
	}

	/**
	 * "What is the plan?" already has an answer and it is in the work record, so it is spoken from
	 * there. False when there is no open commitment to answer from, which sends the wish down the
	 * ordinary path instead of leaving it unanswered.
	 */
	private boolean answerFromWork(WorkLedger work, Wishes.Wish wish, long tick, String intentionId) {
		java.util.Optional<Commitment> owed = work.openCommitment(identity.agentId());
		if (owed.isEmpty()) {
			return false;
		}
		ledger.note(tick, identity.agentId(), intentionId, EvidenceKind.SOCIAL, "", "wish_answered",
				wish.id() + ": " + wish.text() + " — answered from " + owed.get().commitmentId());
		StreamNotices.noted(identity.agentId(), "wish " + wish.id(), "wish-answer",
				owed.get().deliverable().count() + " " + owed.get().deliverable().words());
		return true;
	}
}
