package dev.emi.emi.jemi.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;

import dev.emi.emi.EmiPort;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.FluidUnit;
import dev.emi.emi.jemi.JemiStack;
import dev.emi.emi.jemi.JemiUtil;
import dev.emi.emi.jemi.impl.JemiRecipeSlot.IngredientRenderer;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.ingredient.IRecipeSlotRichTooltipCallback;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;

public class JemiIngredientAcceptor implements IIngredientAcceptor<JemiIngredientAcceptor> {
	public static final Pattern FLUID_END = Pattern.compile("(^|\\s)([\\d,]+)\\s*mB$");
	public final RecipeIngredientRole role;
	public final List<EmiStack> stacks = Lists.newArrayList();

	public JemiIngredientAcceptor(RecipeIngredientRole role) {
		this.role = role;
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	public void coerceStacks(IRecipeSlotRichTooltipCallback tooltipCallback, Map<IIngredientType<?>, IngredientRenderer<?>> renderers) {
		if (tooltipCallback == null && renderers == null) {
			return;
		}
		for (EmiStack stack : stacks) {
			ITypedIngredient typed = JemiUtil.getTyped(stack).orElse(null);
			if (typed != null && (stack instanceof JemiStack || stack.getKey() instanceof Fluid)) {
				List<Component> base = Lists.newArrayList();
				if (renderers != null && renderers.containsKey(typed.getType())) {
					base.addAll(((IngredientRenderer) renderers.get(typed.getType())).renderer().getTooltip(typed.getIngredient(), TooltipFlag.NORMAL));
				}
				if (base.isEmpty() && tooltipCallback != null) {
					JemiRecipeSlot jsr = new JemiRecipeSlot(role, stack);
					JemiTooltipBuilder builder = new JemiTooltipBuilder();
					tooltipCallback.onRichTooltip(jsr, builder);
					for (Either<FormattedText, TooltipComponent> line : builder.getLines()) {
						line.left().ifPresent(text -> {
							if (text instanceof Component component) {
								base.add(component);
							}
						});
					}
				}
				if (base.isEmpty()) {
					continue;
				}
				for (int i = 0; i < 2 && i < base.size(); i++) {
					Component t = base.get(i);
					if (t != null) {
						Matcher m = FLUID_END.matcher(t.getString());
						if (m.find()) {
							long amount = Long.parseLong(m.group(2).replace(",", ""));
							if (amount != stack.getAmount()) {
								stack.setAmount(amount);
							}
						}
					}
				}
			}
		}
	}

	public EmiIngredient build() {
		return EmiIngredient.of(stacks);
	}

	private void addStack(EmiStack stack) {
		if (!stack.isEmpty()) {
			stacks.add(stack);
		}
	}

	@Override
	public JemiIngredientAcceptor add(SlotDisplay slotDisplay) {
		return this;
	}

	@Override
	public <I> JemiIngredientAcceptor add(IIngredientType<I> ingredientType, SlotDisplay slotDisplay) {
		return this;
	}

	@Override
	public JemiIngredientAcceptor add(ItemStack stack) {
		addStack(EmiStack.of(stack));
		return this;
	}

	@Override
	public JemiIngredientAcceptor add(ItemLike item) {
		return add(item.asItem().getDefaultInstance());
	}

	@Override
	public JemiIngredientAcceptor add(ItemStackTemplate template) {
		return add(template.create());
	}

	@Override
	public JemiIngredientAcceptor add(Fluid fluid) {
		return add(fluid, FluidUnit.BUCKET);
	}

	@Override
	public JemiIngredientAcceptor add(Fluid fluid, long amount) {
		addStack(EmiStack.of(fluid, amount));
		return this;
	}

	@Override
	public JemiIngredientAcceptor add(Fluid fluid, long amount, DataComponentPatch component) {
		addStack(EmiStack.of(fluid, component, amount));
		return this;
	}

	@Override
	public JemiIngredientAcceptor add(Ingredient ingredient) {
		for (ItemStack stack : EmiPort.ingredientStacks(ingredient)) {
			add(stack);
		}
		return this;
	}

	@Override
	public <I> JemiIngredientAcceptor add(IIngredientType<I> ingredientType, Ingredient ingredient) {
		if (ingredientType == VanillaTypes.ITEM_STACK) {
			for (ItemStack stack : EmiPort.ingredientStacks(ingredient)) {
				add(stack);
			}
		} else {
			addIngredientStacks(ingredientType, ingredient);
		}
		return this;
	}

	@Override
	public <I> JemiIngredientAcceptor add(IIngredientType<I> ingredientType, I ingredient) {
		addStack(JemiUtil.getStack(ingredientType, ingredient));
		return this;
	}

	@Override
	public <I> JemiIngredientAcceptor add(ITypedIngredient<I> ingredient) {
		return add(ingredient.getType(), ingredient.getIngredient());
	}

	@Override
	public <I> JemiIngredientAcceptor addIngredients(IIngredientType<I> ingredientType, List<@Nullable I> ingredients) {
		for (I i : ingredients) {
			add(ingredientType, i);
		}
		return this;
	}

	@Override
	public JemiIngredientAcceptor addIngredientsUnsafe(List<?> ingredients) {
		for (Object o : ingredients) {
			addStack(JemiUtil.getStack(o));
		}
		return this;
	}

	@Override
	public JemiIngredientAcceptor addFluidStack(Fluid fluid) {
		return add(fluid);
	}

	@Override
	public JemiIngredientAcceptor addFluidStack(Fluid fluid, long amount) {
		return add(fluid, amount);
	}

	@Override
	public JemiIngredientAcceptor addFluidStack(Fluid fluid, long amount, DataComponentPatch componentChanges) {
		return add(fluid, amount, componentChanges);
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public JemiIngredientAcceptor addTypedIngredients(List<ITypedIngredient<?>> ingredients) {
		for (ITypedIngredient<?> i : ingredients) {
			add(((IIngredientType) i.getType()), i.getIngredient());
		}
		return this;
	}

	@Override
	@SuppressWarnings({"rawtypes", "unchecked"})
	public JemiIngredientAcceptor addOptionalTypedIngredients(List<Optional<ITypedIngredient<?>>> ingredients) {
		for (Optional<ITypedIngredient<?>> opt : ingredients) {
			if (opt.isPresent()) {
				ITypedIngredient<?> i = opt.get();
				add(((IIngredientType) i.getType()), i.getIngredient());
			}
		}
		return this;
	}

	@Override
	public JemiIngredientAcceptor addItemStacks(List<ItemStack> itemStacks) {
		for (ItemStack stack : itemStacks) {
			add(stack);
		}
		return this;
	}

	@SuppressWarnings("unchecked")
	private <I> void addIngredientStacks(IIngredientType<I> ingredientType, Ingredient ingredient) {
		for (ItemStack stack : EmiPort.ingredientStacks(ingredient)) {
			add(ingredientType, (I) (Object) stack);
		}
	}
}
