package dev.emi.emi.recipe.special;

import java.util.List;

import com.google.common.collect.Lists;

import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.world.item.Item;
import net.minecraft.resources.Identifier;

public class EmiArmorDyeRecipe extends EmiPatternCraftingRecipe {
	private static final List<EmiIngredient> DYES = Lists.newArrayList();

	public EmiArmorDyeRecipe(Item armor, Identifier id) {
		super(List.of(EmiStack.of(armor), EmiIngredient.of(DYES)), EmiStack.of(armor), id);
	}

	@Override
	public SlotWidget getInputWidget(int slot, int x, int y) {
		return new SlotWidget(EmiStack.EMPTY, x, y);
	}

	@Override
	public SlotWidget getOutputWidget(int x, int y) {
		return new SlotWidget(EmiStack.EMPTY, x, y);
	}
}
