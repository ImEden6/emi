package dev.emi.emi.jemi.impl;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Lists;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.FluidUnit;
import dev.emi.emi.jemi.JemiUtil;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

@SuppressWarnings("unchecked")
public class JemiIngredientConsumer implements IIngredientAcceptor<JemiIngredientConsumer> {
	public List<EmiIngredient> stacks = Lists.newArrayList();

	@Override
	public JemiIngredientConsumer add(SlotDisplay slotDisplay) {
		return this;
	}

	@Override
	public <I> JemiIngredientConsumer add(IIngredientType<I> ingredientType, SlotDisplay slotDisplay) {
		return this;
	}

	@Override
	public JemiIngredientConsumer add(ItemStack stack) {
		stacks.add(EmiStack.of(stack));
		return this;
	}

	@Override
	public JemiIngredientConsumer add(ItemLike item) {
		return add(item.asItem().getDefaultInstance());
	}

	@Override
	public JemiIngredientConsumer add(ItemStackTemplate template) {
		return add(template.create());
	}

	@Override
	public JemiIngredientConsumer add(Ingredient ingredient) {
		for (ItemStack stack : EmiPort.ingredientStacks(ingredient)) {
			add(stack);
		}
		return this;
	}

	@Override
	public <I> JemiIngredientConsumer add(IIngredientType<I> ingredientType, Ingredient ingredient) {
		for (ItemStack stack : EmiPort.ingredientStacks(ingredient)) {
			add(ingredientType, (I) (Object) stack);
		}
		return this;
	}

	@Override
	public <I> JemiIngredientConsumer add(IIngredientType<I> ingredientType, I ingredient) {
		stacks.add(JemiUtil.getStack(ingredientType, ingredient));
		return this;
	}

	@Override
	public <I> JemiIngredientConsumer add(ITypedIngredient<I> ingredient) {
		return add(ingredient.getType(), ingredient.getIngredient());
	}

	@Override
	public <I> JemiIngredientConsumer addIngredients(IIngredientType<I> ingredientType, List<@Nullable I> ingredients) {
		for (I i : ingredients) {
			add(ingredientType, i);
		}
		return this;
	}

	@Override
	public JemiIngredientConsumer addIngredientsUnsafe(List<?> ingredients) {
		for (Object o : ingredients) {
			stacks.add(JemiUtil.getStack(o));
		}
		return this;
	}

	@Override
	public JemiIngredientConsumer addTypedIngredients(List<ITypedIngredient<?>> ingredients) {
		for (ITypedIngredient<?> i : ingredients) {
			add(i);
		}
		return this;
	}

	@Override
	public JemiIngredientConsumer addOptionalTypedIngredients(List<Optional<ITypedIngredient<?>>> ingredients) {
		for (Optional<ITypedIngredient<?>> i : ingredients) {
			if (i.isPresent()) {
				add(i.get());
			}
		}
		return this;
	}

	@Override
	public JemiIngredientConsumer addItemStacks(List<ItemStack> itemStacks) {
		for (ItemStack stack : itemStacks) {
			add(stack);
		}
		return this;
	}

	@Override
	public JemiIngredientConsumer add(Fluid fluid) {
		return add(fluid, FluidUnit.BUCKET);
	}

	@Override
	public JemiIngredientConsumer add(Fluid fluid, long amount) {
		return add(fluid, amount, DataComponentPatch.EMPTY);
	}

	@Override
	public JemiIngredientConsumer add(Fluid fluid, long amount, DataComponentPatch component) {
		stacks.add(EmiStack.of(fluid, component, amount));
		return this;
	}

	@Override
	public JemiIngredientConsumer addFluidStack(Fluid fluid) {
		return add(fluid);
	}

	@Override
	public JemiIngredientConsumer addFluidStack(Fluid fluid, long amount) {
		return add(fluid, amount);
	}

	@Override
	public JemiIngredientConsumer addFluidStack(Fluid fluid, long amount, DataComponentPatch component) {
		return add(fluid, amount, component);
	}
}
