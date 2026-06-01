package dev.emi.emi.recipe.special;

import java.util.List;

import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;

public class EmiBannerShieldRecipe extends EmiPatternCraftingRecipe {
	public EmiBannerShieldRecipe(Identifier id) {
		super(List.of(EmiStack.of(Items.SHIELD), EmiStack.of(Items.WHITE_BANNER)), EmiStack.of(Items.SHIELD), id);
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
