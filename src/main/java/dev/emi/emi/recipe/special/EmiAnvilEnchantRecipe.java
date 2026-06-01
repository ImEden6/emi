package dev.emi.emi.recipe.special;

import java.util.List;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.resources.Identifier;

public class EmiAnvilEnchantRecipe implements EmiRecipe {
	private final Identifier id;
	private final EmiStack tool;
	private final EmiStack book;

	public EmiAnvilEnchantRecipe(Item tool, Enchantment enchantment, int level, Identifier id) {
		this.id = id;
		this.tool = EmiStack.of(tool);
		this.book = EmiStack.EMPTY;
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return VanillaEmiRecipeCategories.ANVIL_REPAIRING;
	}

	@Override
	public Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return List.of(tool, book);
	}

	@Override
	public List<EmiStack> getOutputs() {
		return List.of(tool);
	}

	@Override
	public int getDisplayWidth() {
		return 134;
	}

	@Override
	public int getDisplayHeight() {
		return 72;
	}

	@Override
	public void addWidgets(WidgetHolder widgets) {
	}
}
