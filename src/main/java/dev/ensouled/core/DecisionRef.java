package dev.ensouled.core;

/**
 * The decision a motor frame is allowed to execute.
 *
 * <p>This is deliberately not a copy of the decision package: it names the package by its message
 * id and carries the typed fields a body must be able to check against that package (the skill, the
 * corpus verb, the verb basis and the qualified gate token). A body that cannot find the named
 * standing package refuses the frame; it does not substitute the newest decision it happened to
 * read, which is how a motor frame and its explanation drift apart.
 */
public record DecisionRef(String decisionId, String skillId, String verb, String verbBasis,
		String token, String establishment, long tick) {

	public DecisionRef {
		decisionId = decisionId == null ? "" : decisionId;
		skillId = skillId == null ? "" : skillId;
		verb = verb == null ? "" : verb;
		verbBasis = verbBasis == null ? "" : verbBasis;
		token = token == null ? "" : token;
		establishment = establishment == null ? "" : establishment;
	}

	public boolean named() {
		return !decisionId.isBlank() && !skillId.isBlank();
	}
}
