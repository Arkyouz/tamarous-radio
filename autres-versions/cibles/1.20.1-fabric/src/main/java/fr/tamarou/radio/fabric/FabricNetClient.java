package fr.tamarou.radio.fabric;

import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.net.RadioNet;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/** Les messages, côté joueur (Fabric 1.20.1). */
final class FabricNetClient {
    private FabricNetClient() {}

    static void init() {
        RadioMod.toServer = m -> ClientPlayNetworking.send(
                m instanceof RadioNet.AddEntry ? FabricNet.ADD_ENTRY : FabricNet.CONTROL, FabricNet.write(m));
        ClientPlayNetworking.registerGlobalReceiver(FabricNet.SERVER_INFO, (mc, handler, buf, reply) -> {
            RadioNet.ServerInfo m = RadioNet.ServerInfo.read(buf);
            mc.execute(() -> RadioMod.onServerInfo.accept(m));
        });
    }
}
