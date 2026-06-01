package dev.emi.emi.jemi.impl;

import java.util.Collection;
import java.util.List;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;

import dev.emi.emi.EmiPort;
import dev.emi.emi.runtime.EmiLog;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public class JemiTooltipBuilder implements ITooltipBuilder {
	public final List<ClientTooltipComponent> tooltip = Lists.newArrayList();

	@Override
	public void add(FormattedText component) {
		if (component instanceof Component text) {
			tooltip.add(ClientTooltipComponent.create(text.getVisualOrderText()));
		}
	}

	@Override
	public void addAll(Collection<? extends FormattedText> components) {
		for (FormattedText v : components) {
			add(v);
		}
	}

	@Override
	public void add(TooltipComponent data) {
		try {
			tooltip.add(ClientTooltipComponent.create(data));
		} catch (Exception e) {
			EmiLog.error("Error converting TooltipComponent", e);
		}
	}

	@Override
	public void addKeyUsageComponent(String keyMapping, IJeiKeyMapping jeiKeyMapping) {
		add(EmiPort.literal(keyMapping));
	}

	@Override
	public void setIngredient(ITypedIngredient<?> typedIngredient) {
	}

	@Override
	public void clearIngredient() {
	}

	@Override
	public List<Either<FormattedText, TooltipComponent>> getLines() {
		return Lists.newArrayList();
	}
}
