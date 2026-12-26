package fr.tamarou.radio;

import com.mojang.logging.LogUtils;
import fr.tamarou.radio.block.RadioBlock;
import fr.tamarou.radio.block.RadioBlockEntity;
import fr.tamarou.radio.block.SpeakerBlock;
import fr.tamarou.radio.block.SpeakerBlockEntity;
import fr.tamarou.radio.item.PortableRadioItem;
import fr.tamarou.radio.item.SpeakerItem;
import fr.tamarou.radio.net.RadioNet;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.slf4j.Logger;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Le mod, sans rien de propre à Forge ou Fabric : chaque loader enregistre les objets créés ici, remplit les
 * champs ci-dessous et branche les événements.
 */
public final class RadioMod {
    public static final String MODID = "radio";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static Supplier<RadioBlock> RADIO;
    /** La radio-cassette : même radio, autre look. */
    public static Supplier<RadioBlock> BOOMBOX;
    /** Enceintes : un caisson en bois, et une grande enceinte de concert qui porte deux fois plus loin. */
    public static Supplier<SpeakerBlock> SPEAKER;
    public static Supplier<SpeakerBlock> SPEAKER_BIG;
    public static Supplier<BlockItem> RADIO_ITEM;
    public static Supplier<BlockItem> BOOMBOX_ITEM;
    public static Supplier<SpeakerItem> SPEAKER_ITEM;
    public static Supplier<SpeakerItem> SPEAKER_BIG_ITEM;
    /** La radio portable : un objet, pas un bloc. */
    public static Supplier<PortableRadioItem> PORTABLE_RADIO;
    public static Supplier<BlockEntityType<RadioBlockEntity>> RADIO_BE;
    public static Supplier<BlockEntityType<SpeakerBlockEntity>> SPEAKER_BE;
    /** Le son « porteur » des radios : le vrai son est fourni par le mod au moment de jouer. */
    public static Supplier<SoundEvent> RADIO_STREAM;

    /** Rempli par le loader : dossier config, et envoi d'un message au serveur (côté joueur). */
    public static Path configDir;
    public static Consumer<CustomPacketPayload> toServer = p -> {};
    /** Le côté client se branche ici pour recevoir les messages du serveur. */
    public static Consumer<RadioNet.ServerInfo> onServerInfo = m -> {};

    private static final Set<RadioBlockEntity> CLIENT_RADIOS = new HashSet<>();
    private static final Set<SpeakerBlockEntity> CLIENT_SPEAKERS = new HashSet<>();

    private RadioMod() {}

    // ---------- Création (appelée par le loader au moment d'enregistrer) ----------

    public static RadioBlock newRadio() {
        return new RadioBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion(), RadioBlock.WOOD);
    }

    public static RadioBlock newBoombox() {
        return new RadioBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(1.5f).sound(SoundType.METAL).noOcclusion(), RadioBlock.BOOMBOX);
    }

    public static SpeakerBlock newSpeaker() {
        return new SpeakerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion(), false);
    }

    public static SpeakerBlock newSpeakerBig() {
        return new SpeakerBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2f).sound(SoundType.WOOL).noOcclusion(), true);
    }

    public static BlockItem newBlockItem(Block b) {
        return new BlockItem(b, new Item.Properties());
    }

    public static SpeakerItem newSpeakerItem(Block b) {
        return new SpeakerItem(b, new Item.Properties());
    }

    public static PortableRadioItem newPortable() {
        return new PortableRadioItem(new Item.Properties().stacksTo(1));
    }

    public static SoundEvent newStreamSound() {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MODID, "radio_stream"));
    }

    @SuppressWarnings("DataFlowIssue")
    public static BlockEntityType<RadioBlockEntity> newRadioType() {
        return BlockEntityType.Builder.of(RadioBlockEntity::new, RADIO.get(), BOOMBOX.get()).build(null);
    }

    @SuppressWarnings("DataFlowIssue")
    public static BlockEntityType<SpeakerBlockEntity> newSpeakerType() {
        return BlockEntityType.Builder.of(SpeakerBlockEntity::new, SPEAKER.get(), SPEAKER_BIG.get()).build(null);
    }

    /** Dans l'ordre des onglets créatifs (blocs fonctionnels et redstone). */
    public static List<Item> creativeItems() {
        return List.of(RADIO_ITEM.get(), BOOMBOX_ITEM.get(), PORTABLE_RADIO.get(), SPEAKER_ITEM.get(), SPEAKER_BIG_ITEM.get());
    }

    // ---------- En jeu ----------

    /** Radios chargées chez le joueur (côté client seulement). */
    public static Set<RadioBlockEntity> clientRadios() {
        return CLIENT_RADIOS;
    }

    /** Enceintes chargées chez le joueur (côté client seulement). */
    public static Set<SpeakerBlockEntity> clientSpeakers() {
        return CLIENT_SPEAKERS;
    }

    /** Ce joueur a-t-il le droit de poser une radio ici ? Sinon, le lui dit. */
    public static boolean mayPlace(ServerPlayer p) {
        if (RadioConfig.WHO_CAN_PLACE.get() == RadioConfig.Who.EVERYONE || p.hasPermissions(2)) return true;
        p.displayClientMessage(Component.translatable("radio.msg.no_place"), true);
        return false;
    }

    /** Ce que le serveur autorise, à envoyer à chaque joueur qui se connecte. */
    public static RadioNet.ServerInfo serverInfo() {
        return new RadioNet.ServerInfo(RadioConfig.ALLOW_SEARCH.get(), RadioConfig.ALLOW_STATIONS.get(), RadioConfig.MAX_RANGE.get());
    }
}
