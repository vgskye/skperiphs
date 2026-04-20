package vg.skye.ccaddon;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import dan200.computercraft.api.turtle.TurtleUpgradeSerialiser;
import dan200.computercraft.shared.network.NetworkMessage;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vg.skye.ccaddon.speaker.peripheral.SpeakerBlock;
import vg.skye.ccaddon.speaker.peripheral.PocketSpeaker;
import vg.skye.ccaddon.speaker.peripheral.SpeakerBlockEntity;
import vg.skye.ccaddon.speaker.peripheral.TurtleSpeaker;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public class SkyesPeripherals implements ModInitializer {
	public static final String MOD_ID = "skyes-peripherals";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		PeripheralLookup.get().registerForBlockEntity((b, d) -> b.peripheral(), SPEAKER_TILE);
//		ComputerCraftAPI.registerTurtleUpgrade(new TurtleSpeaker(id("speaker"), new ItemStack(SPEAKER_ITEM)));
//		ComputerCraftAPI.registerPocketUpgrade(new PocketSpeaker(id("speaker"), new ItemStack(SPEAKER_ITEM)));
	}

	public static ResourceLocation id(String id) {
		return new ResourceLocation(MOD_ID, id);
	}

	public static final SpeakerBlock SPEAKER =
			register( "speaker", new SpeakerBlock(
					BlockBehaviour.Properties.of().strength(2).mapColor(MapColor.GOLD)
			));
	public static final BlockEntityType<SpeakerBlockEntity> SPEAKER_TILE = ofBlock(SPEAKER, "speaker", (blockPos, blockState) -> new SpeakerBlockEntity(SkyesPeripherals.SPEAKER_TILE, blockPos, blockState));

	public static final BlockItem SPEAKER_ITEM =
			itemOfBlock( SPEAKER, BlockItem::new );

	private static <T extends BlockEntity> BlockEntityType<T> ofBlock(Block block, String id, BiFunction<BlockPos, BlockState, T> factory) {
		Objects.requireNonNull(factory);
		BlockEntityType<T> blockEntityType = FabricBlockEntityTypeBuilder.create(factory::apply, new Block[]{block}).build();
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(id), blockEntityType);
	}

	private static <B extends Block, I extends Item> I itemOfBlock(B parent, BiFunction<B, Item.Properties, I> supplier )
	{
		return Registry.register( BuiltInRegistries.ITEM, BuiltInRegistries.BLOCK.getKey( parent ), supplier.apply( parent, new Item.Properties() ) );
	}

	private static <T extends Block> T register( String id, T value )
	{
		return Registry.register( BuiltInRegistries.BLOCK, id(id), value );
	}

	public static void sendToAllPlayers(Packet packet, MinecraftServer server) {
		server.getPlayerList().broadcastAll(new ClientboundCustomPayloadPacket(packet.getId(), packet.encode()));
	}

	public static void sendToAllTracking(Packet packet, LevelChunk chunk) {
		Consumer<ServerPlayer> sender = (p) -> {
			p.connection.send(new ClientboundCustomPayloadPacket(packet.getId(), packet.encode()));
		};
		((ServerChunkCache)chunk.getLevel().getChunkSource()).chunkMap.getPlayers(chunk.getPos(), false).forEach(sender);
	}

	public static void sendToAllAround(Packet packet, Level world, Vec3 pos, double range) {
		world.getServer().getPlayerList().broadcast(null, pos.x, pos.y, pos.z, range, world.dimension(), new ClientboundCustomPayloadPacket(packet.getId(), packet.encode()));
	}
}