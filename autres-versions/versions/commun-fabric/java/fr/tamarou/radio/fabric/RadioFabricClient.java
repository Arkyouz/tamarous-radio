package fr.tamarou.radio.fabric;

import fr.tamarou.radio.client.RadioClient;
import fr.tamarou.radio.client.RadioModClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

/** Côté joueur uniquement. */
public final class RadioFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricConfig.loadClient();
        RadioModClient.init();
        FabricNetClient.init();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> RadioClient.tick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> mc.execute(RadioClient::onLogout));
    }
}
