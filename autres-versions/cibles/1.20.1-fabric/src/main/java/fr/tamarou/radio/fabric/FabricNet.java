package fr.tamarou.radio.fabric;

import fr.tamarou.radio.RadioMod;
import fr.tamarou.radio.net.RadioNet;
import fr.tamarou.radio.server.ServerHandlers;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Les messages, côté serveur (Fabric 1.20.1). */
final class FabricNet {
    static final ResourceLocation ADD_ENTRY = new ResourceLocation(RadioMod.MODID, "add_entry");
    static final ResourceLocation CONTROL = new ResourceLocation(RadioMod.MODID, "control");
    static final ResourceLocation SERVER_INFO = new ResourceLocation(RadioMod.MODID, "server_info");

    private FabricNet() {}

    static void init() {
        // Le message est lu tout de suite, puis traité dans le fil du serveur
        ServerPlayNetworking.registerGlobalReceiver(ADD_ENTRY, (server, player, handler, buf, reply) -> {
            RadioNet.AddEntry m = RadioNet.AddEntry.read(buf);
            server.execute(() -> ServerHandlers.addEntry(m, player));
        });
        ServerPlayNetworking.registerGlobalReceiver(CONTROL, (server, player, handler, buf, reply) -> {
            RadioNet.Control m = RadioNet.Control.read(buf);
            server.execute(() -> ServerHandlers.control(m, player));
        });
    }

    static FriendlyByteBuf write(RadioNet.Msg m) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        m.write(buf);
        return buf;
    }

    static void sendTo(ServerPlayer p, RadioNet.ServerInfo info) {
        if (ServerPlayNetworking.canSend(p, SERVER_INFO)) ServerPlayNetworking.send(p, SERVER_INFO, write(info));
    }
}
