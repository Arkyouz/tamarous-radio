package fr.tamarou.radio.fabric;

import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.net.RadioNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Les messages, côté joueur (Fabric 1.21.1). */
final class FabricNetClient {
    private FabricNetClient() {}

    static void init() {
        RadioMod.toServer = ClientPlayNetworking::send;
        ClientPlayNetworking.registerGlobalReceiver(RadioNet.ServerInfo.TYPE, (m, ctx) -> RadioMod.onServerInfo.accept(m));
    }
}
