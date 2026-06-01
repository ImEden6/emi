package dev.emi.emi.screen;

import dev.emi.emi.EmiPort;
import dev.emi.emi.config.EmiConfig;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
public class DisabledToast implements Toast {
	@Override
	public Visibility getWantedVisibility() {
		return Visibility.SHOW;
	}

	@Override
	public void update(ToastManager manager, long time) {
		if (time > 8_000 || EmiConfig.enabled) {
			manager.clear();
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor raw, Font font, long time) {
		EmiDrawContext context = EmiDrawContext.wrap(raw);
		context.resetColor();
		// Toast background rendering omitted for 26.1 port
		context.drawCenteredText(EmiPort.translatable("emi.disabled"), width() / 2, 7);
		context.drawCenteredText(EmiConfig.toggleVisibility.getBindText(), width() / 2, 18);
	}
}
