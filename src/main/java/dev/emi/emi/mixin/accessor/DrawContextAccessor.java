package dev.emi.emi.mixin.accessor;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;

@Mixin(GuiGraphicsExtractor.class)
public interface DrawContextAccessor {

	@Invoker("tooltip")
	void invokeDrawTooltip(Font textRenderer, List<ClientTooltipComponent> components, int x, int y,
			ClientTooltipPositioner positioner, @Nullable Identifier backgroundSprite);
}
