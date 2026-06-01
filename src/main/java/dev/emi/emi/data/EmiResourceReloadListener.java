package dev.emi.emi.data;

import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.resources.Identifier;

public interface EmiResourceReloadListener extends PreparableReloadListener {

	Identifier getEmiId();
}
