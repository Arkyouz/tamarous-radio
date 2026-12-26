package fr.tamarou.radio.fabric;

import fr.tamarou.radio.net.RadioNet;
import fr.tamarou.radio.server.ServerHandlers;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

/** Les messages, côté serveur (Fabric 1.21.1). */
final class FabricNet {
    private FabricNet() {}

    static void init() {
        PayloadTypeRegistry.playC2S().register(RadioNet.AddEntry.TYPE, RadioNet.AddEntry.CODEC);
        PayloadTypeRegistry.playC2S().register(RadioNet.Control.TYPE, RadioNet.Control.CODEC);
        PayloadTypeRegistry.playS2C().register(RadioNet.ServerInfo.TYPE, RadioNet.ServerInfo.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RadioNet.AddEntry.TYPE, (m, ctx) -> ServerHandlers.addEntry(m, ctx.player()));
        ServerPlayNetworking.registerGlobalReceiver(RadioNet.Control.TYPE, (m, ctx) -> ServerHandlers.control(m, ctx.player()));
    }

    static void sendTo(ServerPlayer p, RadioNet.ServerInfo info) {
        if (ServerPlayNetworking.canSend(p, RadioNet.ServerInfo.TYPE)) ServerPlayNetworking.send(p, info);
    }
}
