package dev.emi.emi.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.blaze3d.platform.Window;

import dev.emi.emi.runtime.EmiLog;
import dev.emi.emi.screen.EmiScreenManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
	@Shadow @Final
	private Minecraft minecraft;
	@Shadow
	private double xpos;
	@Shadow
	private double ypos;
	@Shadow
	private MouseButtonInfo activeButton;

	@Inject(at = @At("HEAD"), method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V", cancellable = true)
	private void onButton(long window, MouseButtonInfo button, int action, CallbackInfo info) {
		try {
			Screen screen = minecraft.screen;
			if (screen instanceof AbstractContainerScreen<?>) {
				Window win = minecraft.getWindow();
				double mx = MouseHandler.getScaledXPos(win, this.xpos);
				double my = MouseHandler.getScaledYPos(win, this.ypos);
				int btn = button.button();
				if (action == 1) {
					if (EmiScreenManager.mouseClicked(mx, my, btn)) {
						info.cancel();
					}
				} else if (action == 0) {
					if (EmiScreenManager.mouseReleased(mx, my, btn)) {
						info.cancel();
					}
				}
			}
		} catch (Exception e) {
			EmiLog.error("Error while handling mouse press", e);
		}
	}

	@Inject(at = @At("TAIL"), method = "handleAccumulatedMovement()V")
	private void handleAccumulatedMovement(CallbackInfo info) {
		try {
			Screen screen = minecraft.screen;
			if (screen instanceof AbstractContainerScreen<?> && activeButton != null) {
				Window win = minecraft.getWindow();
				double mx = MouseHandler.getScaledXPos(win, this.xpos);
				double my = MouseHandler.getScaledYPos(win, this.ypos);
				double dx = this.minecraft.mouseHandler.getXVelocity();
				double dy = this.minecraft.mouseHandler.getYVelocity();
				EmiScreenManager.mouseDragged(mx, my, activeButton.button(), dx, dy);
			}
		} catch (Exception e) {
			EmiLog.error("Error while handling mouse drag", e);
		}
	}

	@Inject(at = @At("HEAD"), method = "onScroll(JDD)V", cancellable = true)
	private void onScroll(long window, double horizontal, double vertical, CallbackInfo info) {
		try {
			Screen screen = minecraft.screen;
			if (screen instanceof AbstractContainerScreen<?>) {
				Window win = minecraft.getWindow();
				double amount = (minecraft.options.discreteMouseScroll().get() ? Math.signum(vertical) : vertical)
						* minecraft.options.mouseWheelSensitivity().get();
				double mx = MouseHandler.getScaledXPos(win, xpos);
				double my = MouseHandler.getScaledYPos(win, ypos);
				if (EmiScreenManager.mouseScrolled(mx, my, amount)) {
					info.cancel();
				}
			}
		} catch (Exception e) {
			EmiLog.error("Error while handling mouse scroll", e);
		}
	}
}
