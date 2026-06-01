package dev.emi.emi.mixin;

import java.util.Collection;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.Ordering;

import dev.emi.emi.config.EffectLocation;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.mixin.accessor.HandledScreenAccessor;
import dev.emi.emi.platform.EmiAgnos;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.EffectsInInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;

@Mixin(EffectsInInventory.class)
public class AbstractInventoryScreenMixin {
	@Unique
	private static boolean hasInventoryTabs = EmiAgnos.isModLoaded("inventorytabs");

	@Shadow
	private AbstractContainerScreen<?> screen;

	@Shadow
	private Minecraft minecraft;

	@Shadow
	private void extractEffects(GuiGraphicsExtractor draw, Collection<MobEffectInstance> effects, int x, int spacing,
			int mouseX, int mouseY, int height) {
		throw new UnsupportedOperationException();
	}

	@Shadow
	private Component getEffectName(MobEffectInstance effect) {
		throw new UnsupportedOperationException();
	}

	@Inject(at = @At("HEAD"), method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V", cancellable = true)
	private void extractRenderState(GuiGraphicsExtractor draw, int mouseX, int mouseY, CallbackInfo info) {
		if (EmiConfig.effectLocation == EffectLocation.HIDDEN) {
			info.cancel();
		} else if (EmiConfig.effectLocation == EffectLocation.TOP) {
			emi$drawCenteredEffects(draw, mouseX, mouseY);
			info.cancel();
		}
	}

	@ModifyVariable(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V",
			at = @At(value = "INVOKE",
					target = "Lnet/neoforged/neoforge/client/event/ScreenEvent$RenderInventoryMobEffects;isCompact()Z",
					shift = At.Shift.AFTER),
			ordinal = 0)
	private boolean squishEffects(boolean wide) {
		return !EmiConfig.effectLocation.compressed;
	}

	@ModifyVariable(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V",
			at = @At(value = "INVOKE",
					target = "Lnet/neoforged/neoforge/client/event/ScreenEvent$RenderInventoryMobEffects;getHorizontalOffset()I",
					shift = At.Shift.AFTER),
			ordinal = 1)
	private int changeEffectSpace(int original) {
		HandledScreenAccessor handled = (HandledScreenAccessor) screen;
		return switch (EmiConfig.effectLocation) {
			case RIGHT, RIGHT_COMPRESSED, HIDDEN -> original;
			case TOP -> handled.getX();
			case LEFT_COMPRESSED -> handled.getX() - 2 - 32;
			case LEFT -> handled.getX() - 2 - 120;
		};
	}

	private void emi$drawCenteredEffects(GuiGraphicsExtractor raw, int mouseX, int mouseY) {
		EmiDrawContext context = EmiDrawContext.wrap(raw);
		context.resetColor();
		Collection<MobEffectInstance> effects = Ordering.natural().sortedCopy(minecraft.player.getActiveEffects());
		int size = effects.size();
		if (size == 0) {
			return;
		}
		HandledScreenAccessor handled = (HandledScreenAccessor) screen;
		boolean wide = size == 1;
		int y = handled.getY() - 34;
		if (screen instanceof CreativeModeInventoryScreen || hasInventoryTabs) {
			y -= 28;
			if (screen instanceof CreativeModeInventoryScreen && EmiAgnos.isForge()) {
				y -= 22;
			}
		}
		int xOff = 34;
		if (wide) {
			xOff = 122;
		} else if (size > 5) {
			xOff = (handled.getBackgroundWidth() - 32) / (size - 1);
		}
		int width = (size - 1) * xOff + (wide ? 120 : 32);
		int x = handled.getX() + (handled.getBackgroundWidth() - width) / 2;
		int restoreTop = handled.getY();
		try {
			handled.setY(y);
			this.extractEffects(context.raw(), effects, x, xOff, mouseX, mouseY, 32);
		} finally {
			handled.setY(restoreTop);
		}
		if (size > 1) {
			float tickRate = minecraft.level != null ? minecraft.level.tickRateManager().tickrate() : 20.0f;
			for (MobEffectInstance inst : effects) {
				int ew = wide ? 120 : 32;
				if (mouseX >= x && mouseX < x + ew && mouseY >= y && mouseY < y + 32) {
					List<Component> list = List.of(getEffectName(inst), MobEffectUtil.formatDuration(inst, 1.0f, tickRate));
					context.raw().setComponentTooltipForNextFrame(minecraft.font, list, mouseX, Math.max(mouseY, 16));
					break;
				}
				x += xOff;
			}
		}
	}
}
