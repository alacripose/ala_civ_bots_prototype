package dev.ensouled.core;

/** One body, one active motor program at a time. */
public interface Motor {
	/**
	 * The decision that authorises the next motor program. A motor with a durable transport (the
	 * file bridge) writes it onto the frame; an in-process motor has nothing to prove by carrying it.
	 */
	default void bindDecision(DecisionRef decision) {
	}

	/** Start a bounded motor program. Fails if a program is already active. */
	void start(MotorCommand command);

	/** Poll the active program, or return a cancelled result when idle. */
	MotorResult poll();

	void cancel();

	boolean busy();
}
