package dev.emi.emi.screen.tooltip;


import dev.emi.emi.EmiPort;
import dev.emi.emi.runtime.EmiDrawContext;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

public interface EmiTooltipComponent extends ClientTooltipComponent {

	default void drawTooltip(EmiDrawContext context, TooltipRenderData tooltip) {
	}

	default void drawTooltipText(TextRenderData text) {
	}

	@Override
	default void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor draw) {
		EmiDrawContext context = EmiDrawContext.wrap(draw);
		context.push();
		drawTooltip(context, new TooltipRenderData(font, draw, x, y));
		context.pop();
	}

	@Override
	default void extractText(GuiGraphicsExtractor draw, Font font, int x, int y) {
		drawTooltipText(new TextRenderData(font, draw, x, y));
	}

	class TextRenderData {
		public final Font renderer;
		public final GuiGraphicsExtractor draw;
		public final int x, y;

		public TextRenderData(Font renderer, GuiGraphicsExtractor draw, int x, int y) {
			this.renderer = renderer;
			this.draw = draw;
			this.x = x;
			this.y = y;
		}

		public void draw(String text, int x, int y, int color, boolean shadow) {
			draw(EmiPort.literal(text), x, y, color, shadow);
		}

		public void draw(Component text, int x, int y, int color, boolean shadow) {
			if (shadow) {
				draw.text(renderer, text, this.x + x, this.y + y, color);
			} else {
				draw.text(renderer, text, this.x + x, this.y + y, color, false);
			}
		}
	}

	class TooltipRenderData {
		public final Font text;
		public final GuiGraphicsExtractor draw;
		public final int x, y;

		public TooltipRenderData(Font text, GuiGraphicsExtractor draw, int x, int y) {
			this.text = text;
			this.draw = draw;
			this.x = x;
			this.y = y;
		}
	}
}
