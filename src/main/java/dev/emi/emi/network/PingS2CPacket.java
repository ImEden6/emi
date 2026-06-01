package dev.emi.emi.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import dev.emi.emi.platform.EmiClient;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class PingS2CPacket implements EmiPacket {

	public PingS2CPacket() {
	}

	public PingS2CPacket(FriendlyByteBuf buf) {
	}

	@Override
	public void write(RegistryFriendlyByteBuf buf) {
	}

	@Override
	public void apply(Player player) {
		EmiClient.onServer = true;
	}

	@Override
	public CustomPacketPayload.Type<PingS2CPacket> type() {
		return EmiNetwork.PING;
	}
}
