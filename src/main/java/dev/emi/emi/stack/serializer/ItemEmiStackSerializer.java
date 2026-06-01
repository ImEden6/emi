package dev.emi.emi.stack.serializer;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.ItemEmiStack;
import dev.emi.emi.api.stack.serializer.EmiStackSerializer;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;

public class ItemEmiStackSerializer implements EmiStackSerializer<ItemEmiStack> {

	@Override
	public String getType() {
		return "item";
	}

	@Override
	public EmiStack create(Identifier id, DataComponentPatch componentChanges, long amount) {
		ItemStack stack = new ItemStack(EmiPort.getItemRegistry().get(id).orElseThrow(), 1);
		stack.applyComponents(componentChanges);
		return EmiStack.of(stack, amount);
	}
}
