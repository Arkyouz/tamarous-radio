package fr.tamarou.radio.autotest;

import fr.tamarou.radio.RadioConfig;
import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.block.QueueEntry;
import fr.tamarou.radio.block.RadioBlockEntity;
import fr.tamarou.radio.block.SpeakerBlock;
import fr.tamarou.radio.item.PortableRadioItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.GameTestHolder;

/** Vérifie la partie serveur sans ouvrir de fenêtre (gradlew -Pautotest runGameTestServer). Jamais dans le jar publié. */
@GameTestHolder(RadioMod.MODID)
public final class ServerTests {
    private static void check(GameTestHelper h, String what, boolean ok, Object detail) {
        RadioMod.LOGGER.info("[AUTOTEST] {} {} ({})", ok ? "OK  " : "RATE", what, detail);
        if (!ok) h.fail(what + " : " + detail);
    }

    private static QueueEntry song(String t, int sec) {
        return new QueueEntry(QueueEntry.Kind.SONG, t, "Artiste", "", sec, "abcdefghijk", "Steve");
    }

    @GameTest(template = "minecraft:igloo/top", timeoutTicks = 300)
    public static void radio(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos pos = h.absolutePos(new BlockPos(2, 12, 2));
        level.setBlock(pos, RadioMod.RADIO.get().defaultBlockState(), 3);
        RadioBlockEntity be = (RadioBlockEntity) level.getBlockEntity(pos);
        check(h, "radio posée", be != null && !be.isPlaying(), be);
        check(h, "liste des radios du joueur vide sur le serveur", RadioMod.clientRadios().isEmpty(), RadioMod.clientRadios().size());
        check(h, "disque rangé une seule fois", be.insertDisc(new ItemStack(Items.MUSIC_DISC_CAT)) && !be.insertDisc(new ItemStack(Items.MUSIC_DISC_CAT))
                && be.hasDisc("minecraft:cat"), be.discs());
        check(h, "un objet quelconque n'est pas un disque", !be.insertDisc(new ItemStack(Items.STICK)), "bâton");
        be.add(song("courte", 1), false);
        be.add(song("suivante", 200), false);
        check(h, "chanson lancée", be.isPlaying() && be.current().title().equals("courte") && level.getBlockState(pos).getAnalogOutputSignal(level, pos) == 15, be.current());
        CompoundTag saved = be.saveWithFullMetadata(level.registryAccess());
        RadioBlockEntity copy = new RadioBlockEntity(pos, be.getBlockState());
        copy.setLevel(level);
        copy.loadWithComponents(saved, level.registryAccess());
        check(h, "sauvegarde et relecture", copy.queue().equals(be.queue()) && copy.discs().size() == 1 && copy.volume() == be.volume(), copy.queue().size() + " chansons");
        for (String id : new String[]{"radio", "boombox", "portable_radio", "speaker", "speaker_big"}) {
            ResourceLocation rl = ResourceLocation.fromNamespaceAndPath(RadioMod.MODID, id);
            check(h, "recette et objet " + id, level.getRecipeManager().byKey(rl).isPresent() && BuiltInRegistries.ITEM.containsKey(rl), rl);
        }
        check(h, "réglages du serveur", RadioConfig.MAX_RANGE.get() == 48 && RadioConfig.WHO_CAN_PLACE.get() == RadioConfig.Who.EVERYONE, RadioMod.serverInfo());
        // 1 s de chanson + 3 s de chargement + 1,5 s de marge : la suivante doit partir toute seule
        h.runAfterDelay(140, () -> {
            check(h, "passage à la chanson suivante", be.current() != null && be.current().title().equals("suivante"), be.current());
            level.destroyBlock(pos, true);
            var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(6)).stream().map(e -> e.getItem().getItem()).toList();
            check(h, "radio cassée : la radio et ses disques tombent", drops.contains(Items.MUSIC_DISC_CAT) && drops.contains(RadioMod.RADIO_ITEM.get()), drops);
            h.succeed();
        });
    }

    @GameTest(template = "minecraft:igloo/top")
    public static void portable(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ItemStack stack = new ItemStack(RadioMod.PORTABLE_RADIO.get());
        PortableRadioItem.open(stack, level, h.absolutePos(BlockPos.ZERO)).add(song("dans la poche", 100), true);
        RadioBlockEntity again = PortableRadioItem.load(stack, level, h.absolutePos(BlockPos.ZERO));
        check(h, "radio portable rangée dans l'objet", again.current() != null && again.current().title().equals("dans la poche") && again.headphones(), again.current());
        ItemStack speaker = new ItemStack(RadioMod.SPEAKER_ITEM.get());
        SpeakerBlock.setLink(speaker, new BlockPos(1, 2, 3));
        check(h, "enceinte reliée", new BlockPos(1, 2, 3).equals(SpeakerBlock.linkOf(speaker)), SpeakerBlock.linkOf(speaker));
        h.succeed();
    }
}
