package fr.tamarou.radio.forge;

import fr.tamarou.radio.RadioConfig;
import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.block.RadioBlock;
import fr.tamarou.radio.net.RadioNet;
import fr.tamarou.radio.server.ServerHandlers;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.DeferredRegister;

/** Tamarou's Radio pour Forge 1.21.1 : enregistrement des objets, messages réseau, événements. */
@Mod(RadioMod.MODID)
public final class RadioForge {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RadioMod.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RadioMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RadioMod.MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, RadioMod.MODID);

    static final Channel<CustomPacketPayload> CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(RadioMod.MODID, "main"))
            .networkProtocolVersion(1)
            .payloadChannel()
            .play()
            .serverbound()
            .addMain(RadioNet.AddEntry.TYPE, RadioNet.AddEntry.CODEC.cast(), (m, ctx) -> ServerHandlers.addEntry(m, ctx.getSender()))
            .addMain(RadioNet.Control.TYPE, RadioNet.Control.CODEC.cast(), (m, ctx) -> ServerHandlers.control(m, ctx.getSender()))
            .clientbound()
            .addMain(RadioNet.ServerInfo.TYPE, RadioNet.ServerInfo.CODEC.cast(), (m, ctx) -> RadioMod.onServerInfo.accept(m))
            .build();

    public RadioForge(FMLJavaModLoadingContext context) {
        IEventBus bus = context.getModEventBus();
        RadioMod.configDir = FMLPaths.CONFIGDIR.get();
        RadioMod.toServer = p -> CHANNEL.send(p, PacketDistributor.SERVER.noArg());

        RadioMod.RADIO = BLOCKS.register("radio", RadioMod::newRadio);
        RadioMod.BOOMBOX = BLOCKS.register("boombox", RadioMod::newBoombox);
        RadioMod.SPEAKER = BLOCKS.register("speaker", RadioMod::newSpeaker);
        RadioMod.SPEAKER_BIG = BLOCKS.register("speaker_big", RadioMod::newSpeakerBig);
        RadioMod.RADIO_ITEM = ITEMS.register("radio", () -> RadioMod.newBlockItem(RadioMod.RADIO.get()));
        RadioMod.BOOMBOX_ITEM = ITEMS.register("boombox", () -> RadioMod.newBlockItem(RadioMod.BOOMBOX.get()));
        RadioMod.SPEAKER_ITEM = ITEMS.register("speaker", () -> RadioMod.newSpeakerItem(RadioMod.SPEAKER.get()));
        RadioMod.SPEAKER_BIG_ITEM = ITEMS.register("speaker_big", () -> RadioMod.newSpeakerItem(RadioMod.SPEAKER_BIG.get()));
        RadioMod.PORTABLE_RADIO = ITEMS.register("portable_radio", RadioMod::newPortable);
        RadioMod.RADIO_BE = BLOCK_ENTITIES.register("radio", RadioMod::newRadioType);
        RadioMod.SPEAKER_BE = BLOCK_ENTITIES.register("speaker", RadioMod::newSpeakerType);
        RadioMod.RADIO_STREAM = SOUNDS.register("radio_stream", RadioMod::newStreamSound);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        SOUNDS.register(bus);

        context.registerConfig(ModConfig.Type.CLIENT, ForgeConfig.CLIENT);
        context.registerConfig(ModConfig.Type.SERVER, ForgeConfig.SERVER);

        bus.addListener(RadioForge::creativeTab);
        MinecraftForge.EVENT_BUS.addListener(RadioForge::onPlace);
        MinecraftForge.EVENT_BUS.addListener(RadioForge::onLogin);
        if (FMLEnvironment.dist == Dist.CLIENT) RadioForgeClient.init(context);
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            RadioMod.creativeItems().forEach(event::accept);
        }
    }

    private static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getPlacedBlock().getBlock() instanceof RadioBlock && event.getEntity() instanceof ServerPlayer p
                && !RadioMod.mayPlace(p)) event.setCanceled(true);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) CHANNEL.send(RadioMod.serverInfo(), PacketDistributor.PLAYER.with(p));
    }
}
