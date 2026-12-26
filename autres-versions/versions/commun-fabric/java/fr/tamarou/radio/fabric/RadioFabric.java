package fr.tamarou.radio.fabric;

import fr.tamarou.radio.RadioMod;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/** Tamarou's Radio pour Fabric : enregistrement des objets et événements. Les messages sont dans FabricNet. */
public final class RadioFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RadioMod.configDir = FabricLoader.getInstance().getConfigDir();
        FabricConfig.loadServer();

        RadioMod.RADIO = add(BuiltInRegistries.BLOCK, "radio", RadioMod.newRadio());
        RadioMod.BOOMBOX = add(BuiltInRegistries.BLOCK, "boombox", RadioMod.newBoombox());
        RadioMod.SPEAKER = add(BuiltInRegistries.BLOCK, "speaker", RadioMod.newSpeaker());
        RadioMod.SPEAKER_BIG = add(BuiltInRegistries.BLOCK, "speaker_big", RadioMod.newSpeakerBig());
        RadioMod.RADIO_ITEM = add(BuiltInRegistries.ITEM, "radio", new RadioItem(RadioMod.RADIO.get()));
        RadioMod.BOOMBOX_ITEM = add(BuiltInRegistries.ITEM, "boombox", new RadioItem(RadioMod.BOOMBOX.get()));
        RadioMod.SPEAKER_ITEM = add(BuiltInRegistries.ITEM, "speaker", RadioMod.newSpeakerItem(RadioMod.SPEAKER.get()));
        RadioMod.SPEAKER_BIG_ITEM = add(BuiltInRegistries.ITEM, "speaker_big", RadioMod.newSpeakerItem(RadioMod.SPEAKER_BIG.get()));
        RadioMod.PORTABLE_RADIO = add(BuiltInRegistries.ITEM, "portable_radio", RadioMod.newPortable());
        RadioMod.RADIO_BE = add(BuiltInRegistries.BLOCK_ENTITY_TYPE, "radio", RadioMod.newRadioType());
        RadioMod.SPEAKER_BE = add(BuiltInRegistries.BLOCK_ENTITY_TYPE, "speaker", RadioMod.newSpeakerType());
        RadioMod.RADIO_STREAM = add(BuiltInRegistries.SOUND_EVENT, "radio_stream", RadioMod.newStreamSound());

        for (var tab : java.util.List.of(CreativeModeTabs.FUNCTIONAL_BLOCKS, CreativeModeTabs.REDSTONE_BLOCKS)) {
            ItemGroupEvents.modifyEntriesEvent(tab).register(entries -> RadioMod.creativeItems().forEach(i -> entries.accept(i)));
        }
        FabricNet.init();
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> FabricNet.sendTo(handler.player, RadioMod.serverInfo()));
    }

    private static <R, T extends R> Supplier<T> add(Registry<R> registry, String name, T thing) {
        Registry.register(registry, ResourceLocation.tryParse(RadioMod.MODID + ":" + name), thing);
        return () -> thing;
    }

    /** Fabric n'a pas d'événement « bloc posé » : le droit de poser une radio est vérifié ici. */
    private static final class RadioItem extends BlockItem {
        RadioItem(Block block) {
            super(block, new Item.Properties());
        }

        @Override
        public InteractionResult place(BlockPlaceContext ctx) {
            if (ctx.getPlayer() instanceof ServerPlayer p && !RadioMod.mayPlace(p)) {
                p.containerMenu.sendAllDataToRemote(); // le jeu du joueur croit l'avoir posée : on lui rend l'objet
                return InteractionResult.FAIL;
            }
            return super.place(ctx);
        }
    }
}
