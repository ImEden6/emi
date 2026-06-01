package dev.emi.emi.screen;

import java.util.List;

import com.google.common.collect.Lists;

import dev.emi.emi.api.stack.EmiIngredient;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.MultiBufferSource;

/**
 * Batched item rendering is disabled on 26.1 until reimplemented against GuiGraphicsExtractor.
 */
public class StackBatcher {
	public interface Batchable {
		boolean isSideLit();

		boolean isUnbatchable();

		void setUnbatchable();

		void renderForBatch(MultiBufferSource vcp, GuiGraphicsExtractor draw, int x, int y, int z, float delta);
	}

	public static final List<Object> EXTRA_RENDER_LAYERS = Lists.newArrayList();

	public static boolean isEnabled() {
		return false;
	}

	public StackBatcher() {
	}

	public boolean isPopulated() {
		return false;
	}

	public void repopulate() {
	}

	public void begin(int x, int y, int z) {
	}

	public void render(Batchable batchable, GuiGraphicsExtractor draw, int x, int y, float delta) {
	}

	public void render(EmiIngredient stack, GuiGraphicsExtractor draw, int x, int y, float delta) {
		stack.render(draw, x, y, delta);
	}

	public void render(EmiIngredient stack, GuiGraphicsExtractor draw, int x, int y, float delta, int flags) {
		stack.render(draw, x, y, delta, flags);
	}

	public void draw() {
	}

	public static class ClaimedCollection {
		public StackBatcher claim() {
			return new StackBatcher();
		}

		public void unclaim(StackBatcher batcher) {
		}

		public void unclaimAll() {
		}
	}
}
