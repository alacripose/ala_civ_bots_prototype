package dev.ensouled.body;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

import dev.ensouled.core.MotorResult;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.Recipe;
import net.minecraft.recipe.ShapedRecipe;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.world.World;

/**
 * Performs a named crafting recipe through the game's recipe rules.
 *
 * <p>The caller supplies the inventory operations; this class never knows which body it is serving.
 * It validates that every ingredient is present, arranges the recipe's own ingredient list in a
 * crafting grid, asks the recipe for its output, then consumes exactly the slots it filled and hands
 * the resulting stack to the body. The output is never assumed from a table: an unknown or changed
 * recipe is a refusal.
 */
public final class CraftingExecutor {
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

	private CraftingExecutor() {
	}

	public static MotorResult craft(World world, String recipeId, ToIntFunction<String> count,
			BiPredicate<String, Integer> remove, Consumer<ItemStack> give) {
		Identifier id = RecipeDiscovery.identifier(recipeId);
		if (id == null) {
			return MotorResult.failed("unknown_recipe", "not a recipe id: " + recipeId);
		}
		Recipe<?> any = world.getRecipeManager().get(id).orElse(null);
		if (!(any instanceof CraftingRecipe recipe)) {
			return MotorResult.failed("unknown_recipe", "the world has no crafting recipe " + recipeId);
		}
		int width = recipe.fits(2, 2) ? 2 : 3;
		DefaultedList<Ingredient> ingredients = recipe.getIngredients();
		CraftingInventory grid = new CraftingInventory(GRID, width, width);
		Map<String, Integer> needed = new LinkedHashMap<>();
		for (int index = 0; index < ingredients.size(); index++) {
			int slot = slotFor(recipe, index, width);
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
				if (count.applyAsInt(itemId) >= needed.getOrDefault(itemId, 0) + 1) {
					chosen = candidate.copy();
					break;
				}
			}
			if (chosen == null) {
				return MotorResult.failed("ingredients_missing",
						"the body cannot supply " + ingredient.getMatchingStacks().length
								+ " candidate stack(s) for slot " + slot + " of " + recipeId);
			}
			chosen.setCount(1);
			grid.setStack(slot, chosen);
			needed.merge(Registries.ITEM.getId(chosen.getItem()).toString(), 1, Integer::sum);
		}
		if (needed.isEmpty()) {
			return MotorResult.failed("empty_recipe", recipeId + " has no ingredients");
		}
		if (!recipe.matches(grid, world)) {
			return MotorResult.failed("recipe_mismatch",
					recipeId + " did not accept the arranged ingredients");
		}
		ItemStack output = recipe.craft(grid, world.getRegistryManager());
		if (output.isEmpty()) {
			return MotorResult.failed("empty_output", recipeId + " produced nothing");
		}
		for (Map.Entry<String, Integer> entry : needed.entrySet()) {
			if (!remove.test(entry.getKey(), entry.getValue())) {
				return MotorResult.failed("consume_failed",
						"could not consume " + entry.getValue() + " " + entry.getKey()
								+ " for " + recipeId);
			}
		}
		give.accept(output.copy());
		Map<String, String> facts = new LinkedHashMap<>();
		facts.put("recipe", recipe.getId().toString());
		facts.put("output", Registries.ITEM.getId(output.getItem()).toString());
		facts.put("output_count", Integer.toString(output.getCount()));
		facts.put("inputs", needed.toString());
		return MotorResult.success("crafted", "crafted " + output.getCount() + " "
				+ Registries.ITEM.getId(output.getItem()) + " with " + recipe.getId(), facts);
	}

	/**
	 * A shaped recipe keeps its own row width; placing a 1x2 recipe in slots 0 and 1 of a 2x2 grid
	 * would turn a vertical stick pattern into a horizontal one. Shapeless recipes have no shape, so
	 * their ingredients fill the grid in order.
	 */
	static int slotFor(CraftingRecipe recipe, int ingredientIndex, int gridWidth) {
		if (recipe instanceof ShapedRecipe shaped) {
			int recipeWidth = shaped.getWidth();
			if (recipeWidth <= 0) {
				return -1;
			}
			return (ingredientIndex / recipeWidth) * gridWidth + (ingredientIndex % recipeWidth);
		}
		return ingredientIndex;
	}
}
