package dev.emi.emi;

import java.io.InputStream;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jetbrains.annotations.Nullable;


import dev.emi.emi.api.stack.Comparison;
import dev.emi.emi.registry.EmiRecipes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TallFlowerBlock;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.EditBox;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;

/**
 * Multiversion quarantine, to avoid excessive git pain
 */
public final class EmiPort {

	public static List<ItemStack> ingredientStacks(Ingredient ingredient) {
		return ingredient.getValues().stream().map(h -> new ItemStack(h.value())).toList();
	}

	public static Holder<Fluid> fluidHolder(Fluid fluid) {
		return BuiltInRegistries.FLUID.wrapAsHolder(fluid);
	}

	public static MutableComponent literal(String s) {
		return Component.literal(s);
	}

	public static MutableComponent literal(String s, ChatFormatting formatting) {
		return Component.literal(s).withStyle(formatting);
	}

	public static MutableComponent literal(String s, ChatFormatting... formatting) {
		return Component.literal(s).withStyle(formatting);
	}

	public static MutableComponent literal(String s, Style style) {
		return Component.literal(s).setStyle(style);
	}
	
	public static MutableComponent translatable(String s) {
		return Component.translatable(s);
	}
	
	public static MutableComponent translatable(String s, ChatFormatting formatting) {
		return Component.translatable(s).withStyle(formatting);
	}
	
	public static MutableComponent translatable(String s, Object... objects) {
		return Component.translatable(s, objects);
	}

	public static MutableComponent append(MutableComponent text, Component appended) {
		return text.append(appended);
	}

	public static FormattedCharSequence ordered(Component text) {
		return text.getVisualOrderText();
	}

	public static Collection<Identifier> findResources(ResourceManager manager, String prefix, Predicate<String> pred) {
		return manager.listResources(prefix, i -> pred.test(i.toString())).keySet();
	}

	public static InputStream getInputStream(Resource resource) {
		try {
			return resource.open();
		} catch (Exception e) {
			return null;
		}
	}

	public static BannerPatternLayers addRandomBanner(BannerPatternLayers patterns, Random random) {
		var client = Minecraft.getInstance();
		var bannerRegistry = client.level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
		var entries = bannerRegistry.listElements().toList();
		return new BannerPatternLayers.Builder().addAll(patterns)
			.add(entries.get(random.nextInt(entries.size())),
				DyeColor.values()[random.nextInt(DyeColor.values().length)])
			.build();
	}

	public static boolean canTallFlowerDuplicate(TallFlowerBlock tallFlowerBlock) {
		try {
			return true;
		} catch(Exception e) {
			return false;
		}
	}

	public static void draw(BufferBuilder bufferBuilder) {
		MeshData mesh = bufferBuilder.buildOrThrow();
		mesh.close();
	}

	public static int getGuiScale(Minecraft client) {
		return client.getWindow().getGuiScale();
	}

	public static void setPositionTexShader() {
	}

	public static void setPositionColorTexShader() {
	}

	public static Registry<Item> getItemRegistry() {
		return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ITEM);
	}

	public static Registry<Block> getBlockRegistry() {
		return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.BLOCK);
	}

	public static Registry<Fluid> getFluidRegistry() {
		return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.FLUID);
	}

	public static Registry<Potion> getPotionRegistry() {
		return Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.POTION);
	}

	public static Registry<Enchantment> getEnchantmentRegistry() {
		Minecraft client = Minecraft.getInstance();
		return client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
	}

	public static Holder<Enchantment> getEnchantmentHolder(Enchantment enchantment) {
		return getEnchantmentRegistry().wrapAsHolder(enchantment);
	}

	public static boolean isUniversalEnchantment(Enchantment enchantment) {
		return enchantment.definition().primaryItems().map(hs -> hs.size() == 0).orElse(true);
	}

	public static boolean canEnchant(Enchantment enchantment, ItemStack stack) {
		return stack.supportsEnchantment(getEnchantmentHolder(enchantment));
	}

	public static Button newButton(int x, int y, int w, int h, Component name, OnPress action) {
		return Button.builder(name, action).bounds(x, y, w, h).build();
	}

	public static ItemStack getOutput(Recipe<?> recipe) {
		return ItemStack.EMPTY;
	}

	public static void focus(EditBox widget, boolean focused) {
		// Also ensure a current focus-element in the screen is cleared if it changes
		Minecraft client = Minecraft.getInstance();
		if (client != null && client.screen != null) {
			var currentFocus = client.screen.getFocused();
			if (!focused && currentFocus == widget || focused && currentFocus != widget) {
				client.screen.setFocused(null);
			}
		}
		widget.setFocused(focused);
	}

	public static Stream<Item> getDisabledItems() {
		return Stream.empty();
	}

	public static Identifier getId(Recipe<?> recipe) {
		return EmiRecipes.recipeIds.get(recipe);
	}

	public static @Nullable RecipeHolder<?> getRecipe(Identifier id) {
		Minecraft client = Minecraft.getInstance();
		if (client.level != null && id != null) {
			RecipeManager manager = (RecipeManager) client.level.recipeAccess();
			return manager.byKey(ResourceKey.create(Registries.RECIPE, id)).orElse(null);
		}
		return null;
	}

	public static Comparison compareStrict() {
		return Comparison.compareComponents();
	}

	public static ItemStack setPotion(ItemStack stack, Potion potion) {
		stack.set(DataComponents.POTION_CONTENTS, new PotionContents(getPotionRegistry().wrapAsHolder(potion)));
		return stack;
	}

	public static DataComponentPatch emptyExtraData() {
		return DataComponentPatch.EMPTY;
	}

	public static Identifier id(String id) {
		return Identifier.parse(id);
	}

	public static Identifier id(String namespace, String path) {
		return Identifier.fromNamespaceAndPath(namespace, path);
	}

	public static void applyModelViewMatrix() {
	}

	public static KeyEvent keyEvent(int key, int scancode, int modifiers) {
		return new KeyEvent(key, scancode, modifiers);
	}

	public static MouseButtonEvent mouseButton(double x, double y, int button) {
		return new MouseButtonEvent(x, y, new MouseButtonInfo(button, 0));
	}

	public static boolean keyMatches(KeyMapping mapping, int key, int scancode, int modifiers) {
		return mapping.matches(keyEvent(key, scancode, modifiers));
	}
}
