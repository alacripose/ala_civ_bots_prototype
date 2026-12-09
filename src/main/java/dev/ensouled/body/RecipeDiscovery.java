package dev.ensouled.body;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import dev.ensouled.core.CraftProposal;
import dev.ensouled.core.InventorySlot;
import dev.ensouled.core.VisibleBlock;
import dev.ensouled.core.WorldView;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/**
 * Reads the world's recipe graph for one body. This class contains no recipe table: it asks the
 * server's {@link net.minecraft.recipe.RecipeManager} which crafting recipes the inventory can
 * satisfy, arranges those ingredients in a real crafting grid, and takes the output the game's own
 * {@link CraftingRecipe#craft} returns. An unknown recipe is preferred, which is how a body chooses
 * what to try next; the recipe list still belongs to the world, not to this program.
 */
public final class RecipeDiscovery {
	/** Bounded cache: the recipe graph is large, and a body's inventory is unchanged most ticks. */
	private static final int MAX_CACHE = 48;
	private static final Map<String, List<CraftProposal>> CACHE = Collections.synchronizedMap(
			new java.util.LinkedHashMap<>(16, 0.75f, true) {
				@Override
				protected boolean removeEldestEntry(Map.Entry<String, List<CraftProposal>> eldest) {
					return size() > MAX_CACHE;
				}
			});
	/**
	 * A grid is normally owned by a screen. Discovery only needs the inventory half, and no slots
	 * are opened, so this handler is inert; it never syncs to a player.
	 */
	private static final ScreenHandler GRID = new ScreenHandler(null, 0) {
		@Override
		public boolean canUse(PlayerEntity player) {
			return true;
		}

		@Override
		public ItemStack quickMove(PlayerEntity player, int slot) {
			return ItemStack.EMPTY;
		}
	};

	private RecipeDiscovery() {
	}

	/** Is a crafting table close enough to the body that a 3x3 recipe is physically available? */
	public static boolean hasCraftingTable(WorldView view) {
		for (VisibleBlock block : view.visibleBlocks(6)) {
			if (block.blockId().endsWith("crafting_table")) {
				return true;
			}
		}
		return false;
	}

	public static List<CraftProposal> propose(World world, List<InventorySlot> inventory,
			Set<String> learnedRecipeIds, int limit, boolean tableNearby) {
		if (limit <= 0 || inventory == null || inventory.isEmpty()) {
			return List.of();
		}
		Map<String, Integer> held = new LinkedHashMap<>();
		for (InventorySlot slot : inventory) {
			if (slot.count() > 0) {
				held.merge(slot.itemId(), slot.count(), Integer::sum);
			}
		}
		String cacheKey = cacheKey(world, inventory, tableNearby);
		List<CraftProposal> cached = CACHE.get(cacheKey);
		if (cached != null) {
			return ranked(cached, learnedRecipeIds, limit);
		}
		List<CraftProposal> found = new ArrayList<>();
		for (CraftingRecipe recipe : world.getRecipeManager().listAllOfType(RecipeType.CRAFTING)) {
			if (recipe == null || recipe.isEmpty()) {
				continue;
			}
			boolean needsTable = !recipe.fits(2, 2);
			if (needsTable && !tableNearby) {
				continue;
			}
			CraftProposal proposal = arrange(world, recipe, held, needsTable);
			if (proposal != null) {
				found.add(proposal);
			}
		}
		found.sort(Comparator.comparing(CraftProposal::recipeId));
		List<CraftProposal> stable = List.copyOf(found);
		CACHE.put(cacheKey, stable);
		return ranked(stable, learnedRecipeIds, limit);
	}

	private static List<CraftProposal> ranked(List<CraftProposal> found, Set<String> learnedRecipeIds,
			int limit) {
		// A body tries what it has not seen before a recipe it already knows. This is a preference,
		// not a permission: every entry came from the game's graph and every entry is still gated by
		// the routine's inventory preconditions.
		List<CraftProposal> ordered = new ArrayList<>(found);
		ordered.sort(Comparator.comparing((CraftProposal proposal) ->
				learnedRecipeIds != null && learnedRecipeIds.contains(proposal.recipeId()))
				.thenComparing(CraftProposal::recipeId));
		return List.copyOf(ordered.subList(0, Math.min(limit, ordered.size())));
	}

	private static String cacheKey(World world, List<InventorySlot> inventory, boolean tableNearby) {
		StringBuilder key = new StringBuilder(System.identityHashCode(world) + "|" + tableNearby + "|");
		inventory.stream().filter(slot -> slot.count() > 0)
				.sorted(Comparator.comparing(InventorySlot::itemId).thenComparingInt(InventorySlot::slot))
				.forEach(slot -> key.append(slot.itemId()).append('=').append(slot.count()).append(';'));
		return key.toString();
	}

	private static CraftProposal arrange(World world, CraftingRecipe recipe, Map<String, Integer> held,
			boolean needsTable) {
		int width = needsTable ? 3 : 2;
		DefaultedList<Ingredient> ingredients = recipe.getIngredients();
		if (ingredients.isEmpty()) {
			return null;
		}
		CraftingInventory grid = new CraftingInventory(GRID, width, width);
		Map<String, Integer> used = new LinkedHashMap<>();
		for (int index = 0; index < ingredients.size(); index++) {
			int slot = CraftingExecutor.slotFor(recipe, index, width);
			if (slot < 0 || slot >= width * width) {
				continue;
			}
			Ingredient ingredient = ingredients.get(index);
			if (ingredient == null || ingredient.isEmpty()) {
				continue;
			}
			ItemStack chosen = null;
			for (ItemStack candidate : ingredient.getMatchingStacks()) {
				String itemId = Registries.ITEM.getId(candidate.getItem()).toString();
				if (held.getOrDefault(itemId, 0) >= used.getOrDefault(itemId, 0) + 1) {
					chosen = candidate.copy();
					break;
				}
			}
			if (chosen == null) {
				return null;
			}
			chosen.setCount(1);
			grid.setStack(slot, chosen);
			used.merge(Registries.ITEM.getId(chosen.getItem()).toString(), 1, Integer::sum);
		}
		if (used.isEmpty()) {
			return null;
		}
		if (!recipe.matches(grid, world)) {
			return null;
		}
		ItemStack output = recipe.craft(grid, world.getRegistryManager());
		if (output.isEmpty()) {
			return null;
		}
		return new CraftProposal(recipe.getId().toString(),
				Registries.ITEM.getId(output.getItem()).toString(), output.getCount(), used,
				needsTable);
	}

	/** Resolve an item id stated by another mind without accepting an invalid identifier. */
	static Identifier identifier(String raw) {
		try {
			return new Identifier(raw);
		} catch (RuntimeException malformed) {
			return null;
		}
	}
}
