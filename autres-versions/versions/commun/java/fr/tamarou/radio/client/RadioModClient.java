package fr.tamarou.radio.client;

import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.block.RadioBlock;
import fr.tamarou.radio.item.PortableRadioItem;
import net.minecraft.client.Minecraft;

/** Tout ce qui n'existe que chez le joueur. Le loader appelle ensuite RadioClient.tick() et onLogout(). */
public final class RadioModClient {
    private RadioModClient() {}

    public static void init() {
        RadioBlock.openScreen = pos -> Minecraft.getInstance().setScreen(new RadioScreen(pos));
        PortableRadioItem.openScreen = slot -> Minecraft.getInstance().setScreen(RadioScreen.portable(slot));
        RadioMod.onServerInfo = m -> RadioClient.serverInfo = m;
        SelfTest.install();
    }
}
