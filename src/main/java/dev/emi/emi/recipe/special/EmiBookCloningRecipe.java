package dev.emi.emi.recipe.special;

import java.util.List;

import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.world.item.Items;
import net.minecraft.resources.Identifier;

public class EmiBookCloningRecipe extends EmiPatternCraftingRecipe {
	public EmiBookCloningRecipe(Identifier id) {
		super(List.of(EmiStack.of(Items.WRITABLE_BOOK), EmiStack.of(Items.WRITTEN_BOOK)), EmiStack.of(Items.WRITTEN_BOOK), id);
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
