package dev.emi.emi.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

@Mixin(AbstractContainerScreen.class)
public interface HandledScreenAccessor {

	@Accessor("hoveredSlot")
	Slot getFocusedSlot();

	@Accessor("leftPos")
	int getX();

	@Accessor("topPos")
	int getY();

	@Accessor("topPos")
	@Mutable
	void setY(int y);

	@Accessor("imageWidth")
	int getBackgroundWidth();

	@Accessor("imageHeight")
	int getBackgroundHeight();
}
