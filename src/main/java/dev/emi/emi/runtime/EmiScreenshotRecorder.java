package dev.emi.emi.runtime;

import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.EmiPort;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

public class EmiScreenshotRecorder {
	public static void saveScreenshot(String path, int width, int height, Runnable renderer) {
		Minecraft client = Minecraft.getInstance();
		renderer.run();
		int scale = EmiConfig.recipeScreenshotScale < 1 ? EmiPort.getGuiScale(client) : EmiConfig.recipeScreenshotScale;
		Screenshot.grab(client.gameDirectory, path, client.getMainRenderTarget(), scale, message -> {});
	}
}
