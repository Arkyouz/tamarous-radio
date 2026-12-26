package fr.tamarou.radio.forge;

import fr.tamarou.radio.RadioConfig;
import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.block.RadioBlock;
import fr.tamarou.radio.net.RadioNet;
import fr.tamarou.radio.server.ServerHandlers;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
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
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Tamarou's Radio pour Forge et NeoForge 1.20.1 (un seul jar) : enregistrement des objets, messages réseau, événements. */
@Mod(RadioMod.MODID)
public final class RadioForge {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, RadioMod.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, RadioMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RadioMod.MODID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, RadioMod.MODID);

    private static final String PROTOCOL = "1";
    static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(RadioMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    @SuppressWarnings("removal") // la façon plus récente n'existe pas sur NeoForge 1.20.1
    public RadioForge() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext context = ModLoadingContext.get();
        message(0, RadioNet.AddEntry.class, RadioNet.AddEntry::read, NetworkDirection.PLAY_TO_SERVER, ServerHandlers::addEntry);
        message(1, RadioNet.Control.class, RadioNet.Control::read, NetworkDirection.PLAY_TO_SERVER, ServerHandlers::control);
        message(2, RadioNet.ServerInfo.class, RadioNet.ServerInfo::read, NetworkDirection.PLAY_TO_CLIENT, (m, p) -> RadioMod.onServerInfo.accept(m));
        RadioMod.configDir = FMLPaths.CONFIGDIR.get();
        RadioMod.toServer = p -> CHANNEL.sendToServer(p);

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
        if (FMLEnvironment.dist == Dist.CLIENT) RadioForgeClient.init();
    }

    private static <T extends RadioNet.Msg> void message(int id, Class<T> type, Function<FriendlyByteBuf, T> read, NetworkDirection dir, BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.registerMessage(id, type, RadioNet.Msg::write, read, (m, ctx) -> {
            ctx.get().enqueueWork(() -> handler.accept(m, ctx.get().getSender()));
            ctx.get().setPacketHandled(true);
        }, Optional.of(dir));
    }

    private static void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS || event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            RadioMod.creativeItems().forEach(i -> event.accept(i));
        }
    }

    private static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getPlacedBlock().getBlock() instanceof RadioBlock && event.getEntity() instanceof ServerPlayer p
                && !RadioMod.mayPlace(p)) event.setCanceled(true);
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), RadioMod.serverInfo());
    }
}
