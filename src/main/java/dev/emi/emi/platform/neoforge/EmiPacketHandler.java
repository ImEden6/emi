package dev.emi.emi.platform.neoforge;

import dev.emi.emi.EmiPort;
import dev.emi.emi.network.CommandS2CPacket;
import dev.emi.emi.network.CreateItemC2SPacket;
import dev.emi.emi.network.EmiChessPacket;
import dev.emi.emi.network.EmiNetwork;
import dev.emi.emi.network.EmiPacket;
import dev.emi.emi.network.FillRecipeC2SPacket;
import dev.emi.emi.network.PingS2CPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class EmiPacketHandler {
	private static final CustomPacketPayload.Type<EmiChessPacket.S2C> ID_CHESS_CLIENTBOUND = new CustomPacketPayload.Type<>(EmiPort.id("emi:chess_s2c"));
	private static final CustomPacketPayload.Type<EmiChessPacket.C2S> ID_CHESS_SERVERBOUND = new CustomPacketPayload.Type<>(EmiPort.id("emi:chess_c2s"));

	public static void init(RegisterPayloadHandlersEvent event) {
		var registrar = event.registrar("emi").optional();

		registrar.playToServer(EmiNetwork.FILL_RECIPE, codec(FillRecipeC2SPacket::new), EmiPacketHandler::handleServerbound);
		registrar.playToServer(EmiNetwork.CREATE_ITEM, codec(CreateItemC2SPacket::new), EmiPacketHandler::handleServerbound);
		registrar.playToClient(EmiNetwork.PING, codec(PingS2CPacket::new), EmiPacketHandler::handleClientbound);
		registrar.playToClient(EmiNetwork.COMMAND, codec(CommandS2CPacket::new), EmiPacketHandler::handleClientbound);
		registrar.playToServer(ID_CHESS_SERVERBOUND, codec(EmiChessPacket.C2S::new), EmiPacketHandler::handleServerbound);
		registrar.playToClient(ID_CHESS_CLIENTBOUND, codec(EmiChessPacket.S2C::new), EmiPacketHandler::handleClientbound);
	}

	public static EmiPacket wrap(EmiPacket packet) {
		return packet;
	}

	private static <T extends EmiPacket> StreamCodec<RegistryFriendlyByteBuf, T> codec(StreamDecoder<RegistryFriendlyByteBuf, T> reader) {
		return StreamCodec.of((buf, packet) -> packet.write(buf), reader);
	}

	private static void handleServerbound(EmiPacket packet, IPayloadContext context) {
		if (!context.flow().isServerbound()) {
			throw new IllegalArgumentException("Trying to handle serverbound packet on client: " + packet);
		}
		var player = context.player();
		context.enqueueWork(() -> packet.apply(player));
	}

	private static void handleClientbound(EmiPacket packet, IPayloadContext context) {
		if (!context.flow().isClientbound()) {
			throw new IllegalArgumentException("Trying to handle clientbound packet on server: " + packet);
		}
		var player = context.player();
		context.enqueueWork(() -> packet.apply(player));
	}
}
