package dev.ensouled;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dev.ensouled.core.AgentIdentity;
import dev.ensouled.core.AgentMind;
import dev.ensouled.core.AgentMessage;
import dev.ensouled.core.CraftProposal;
import dev.ensouled.core.MindPersistence;
import dev.ensouled.core.Phase1GatePolicy;
import dev.ensouled.core.SkillRegistry;
import dev.ensouled.core.Vec3i;

/**
 * The discovery loop, end to end: the world offers a craft its inventory can satisfy, the generic
 * routine performs it, the inventory delta is verified, and the recipe becomes learned memory. The
 * test fixture's recipe names are arbitrary; production obtains them from the recipe manager.
 */
class CraftDiscoveryTest {
	private static final String AGENT_ID = "agent:craft-test";
	private dev.ensouled.persist.MindJournal journal;

	@BeforeEach
	void openJournal() throws java.io.IOException {
		journal = TestJournal.install("craft");
	}

	@AfterEach
	void closeJournal() {
		TestJournal.uninstall(journal);
	}

	private static AgentMind mind(FakeWorld world) {
		AgentIdentity identity = new AgentIdentity(AGENT_ID, "Maker", "", "unspecified", 0L, 0L, "test");
		return new AgentMind(identity,
				new Phase1GatePolicy(AGENT_ID, new Vec3i(0, 0, 0), 64, 64),
				new FakeMotor(world), SkillRegistry.phase1());
	}

	@Test
	void aRecipeOfferedByTheWorldIsPerformedAndLearned() {
		FakeWorld world = new FakeWorld();
		world.items.put("test:log", 2);
		CraftProposal planks = new CraftProposal("test:planks", "test:planks", 2,
				Map.of("test:log", 1), false);
		CraftProposal sticks = new CraftProposal("test:sticks", "test:stick", 4,
				Map.of("test:planks", 1), false);
		world.recipes.put(planks.recipeId(), planks);
		world.recipes.put(sticks.recipeId(), sticks);
		AgentMind mind = mind(world);

		for (int i = 0; i < 80; i++) {
			world.tick++;
			mind.tick(world);
		}

		assertFalse(mind.ledger().recipes().isEmpty(), "a performed recipe entered learned memory");
		assertTrue(mind.ledger().knownRecipeIds().contains(planks.recipeId())
						|| mind.ledger().knownRecipeIds().contains(sticks.recipeId()),
				"the learned recipe is the one the world recipe graph offered");
		assertTrue(world.items.getOrDefault("test:planks", 0) > 0
						|| world.items.getOrDefault("test:stick", 0) > 0,
				"the output is a real inventory item, not a claimed fact");
		assertTrue(mind.ledger().stats("make").successes() >= 1,
				"the corpus verb 'make' records the verified work");

		AgentMind revived = MindPersistence.restore(MindPersistence.save(mind),
				new Phase1GatePolicy(AGENT_ID, new Vec3i(0, 0, 0), 64, 64),
				new FakeMotor(world), SkillRegistry.phase1());
		assertFalse(revived.ledger().recipes().isEmpty(),
				"a learned recipe survives the session boundary");
	}

	@Test
	void aStatedRecipeKeepsTheSpeakersProvenance() {
		FakeWorld world = new FakeWorld();
		world.items.put("test:log", 1);
		CraftProposal proposal = new CraftProposal("test:planks", "test:planks", 2,
				Map.of("test:log", 1), false);
		dev.ensouled.core.MindLedger ledger = new dev.ensouled.core.MindLedger();

		ledger.learnRecipe(proposal, 42L, "peer:agent:teacher");

		assertEquals(1, ledger.recipes().size());
		assertEquals("peer:agent:teacher", ledger.recipes().get(proposal.recipeId()).learnedFrom());
		assertEquals(proposal.inputs(), ledger.recipes().get(proposal.recipeId()).inputs());

		dev.ensouled.core.MessageBus bus = new dev.ensouled.core.MessageBus();
		AgentMessage stated = bus.teach("agent:teacher", "agent:student", proposal, 7L);
		assertEquals(AgentMessage.RECIPE, stated.speechAct());
		CraftProposal heard = CraftProposal.fromMessage(stated).orElseThrow();
		assertEquals(proposal.outputId(), heard.outputId());
		assertEquals(proposal.inputs(), heard.inputs());
	}
}
