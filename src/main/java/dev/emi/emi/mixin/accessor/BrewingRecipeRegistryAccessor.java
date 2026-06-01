package dev.emi.emi.mixin.accessor;

import java.util.List;

import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PotionBrewing.class)
public interface BrewingRecipeRegistryAccessor {
	@Accessor("containers")
	List<Ingredient> getPotionTypes();

	@SuppressWarnings("rawtypes")
	@Accessor("potionMixes")
	List getPotionRecipes();

	@SuppressWarnings("rawtypes")
	@Accessor("containerMixes")
	List getItemRecipes();
}
