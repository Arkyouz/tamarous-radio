package fr.tamarou.radio.forge;

import fr.tamarou.radio.client.RadioClient;
import fr.tamarou.radio.client.RadioModClient;
import fr.tamarou.radio.client.SettingsScreen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** Côté joueur uniquement. */
final class RadioForgeClient {
    private RadioForgeClient() {}

    static void init(FMLJavaModLoadingContext context) {
        RadioModClient.init();
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(SettingsScreen::new));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent.Post e) -> RadioClient.tick());
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> RadioClient.onLogout());
    }
}
