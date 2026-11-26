package com.tomevoll.routerreborn.network;

import java.util.function.BiConsumer;
import java.util.function.Function;

import com.tomevoll.routerreborn.RouterReborn;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/**
 * Packets follow one shape: a constructor taking the buffer, a static {@code encode(msg, buf)} and a static
 * {@code handle(msg, ctx)} that calls {@code ctx.enqueueWork(...)} for game-thread work.
 */
public final class NetworkHandler {
	public static final SimpleChannel INSTANCE = ChannelBuilder.named(Identifier.fromNamespaceAndPath(RouterReborn.MODID, "main"))
			.networkProtocolVersion(2)
			.simpleChannel();

	private NetworkHandler() {
	}

	public static void init() {
		// modular GUI framework
		toServer(ModuleActionPacket.class, ModuleActionPacket::encode, ModuleActionPacket::new, ModuleActionPacket::handle);
		toClient(ModuleSyncPacket.class, ModuleSyncPacket::encode, ModuleSyncPacket::new, ModuleSyncPacket::handle);

		// storage terminal (crafting grid)
		toServer(S02_PlayerPickupGridPacket.class, S02_PlayerPickupGridPacket::encode, S02_PlayerPickupGridPacket::new, S02_PlayerPickupGridPacket::handle);
		toServer(S03_InsertGridItemToSlot.class, S03_InsertGridItemToSlot::encode, S03_InsertGridItemToSlot::new, S03_InsertGridItemToSlot::handle);
		toServer(S04_ClearCraftingGrid.class, S04_ClearCraftingGrid::encode, S04_ClearCraftingGrid::new, S04_ClearCraftingGrid::handle);
		toClient(C02_CompleteGridList.class, C02_CompleteGridList::encode, C02_CompleteGridList::new, C02_CompleteGridList::handle);
		toClient(C03_GridSlotUpdate.class, C03_GridSlotUpdate::encode, C03_GridSlotUpdate::new, C03_GridSlotUpdate::handle);

		INSTANCE.build();
	}

	private static <M> void toServer(Class<M> type, BiConsumer<M, RegistryFriendlyByteBuf> enc, Function<RegistryFriendlyByteBuf, M> dec, BiConsumer<M, CustomPayloadEvent.Context> handler) {
		INSTANCE.messageBuilder(type, NetworkDirection.PLAY_TO_SERVER).encoder(enc).decoder(dec).consumerNetworkThread(handler).add();
	}

	private static <M> void toClient(Class<M> type, BiConsumer<M, RegistryFriendlyByteBuf> enc, Function<RegistryFriendlyByteBuf, M> dec, BiConsumer<M, CustomPayloadEvent.Context> handler) {
		INSTANCE.messageBuilder(type, NetworkDirection.PLAY_TO_CLIENT).encoder(enc).decoder(dec).consumerNetworkThread(handler).add();
	}

	public static void sendToServer(Object msg) {
		INSTANCE.send(msg, PacketDistributor.SERVER.noArg());
	}

	public static void sendToPlayer(Object msg, ServerPlayer player) {
		INSTANCE.send(msg, PacketDistributor.PLAYER.with(player));
	}
}
