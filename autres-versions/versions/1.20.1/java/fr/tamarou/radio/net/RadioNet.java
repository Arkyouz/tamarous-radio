package fr.tamarou.radio.net;

import fr.tamarou.radio.block.QueueEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

/** Les messages entre le jeu du joueur et le serveur. */
public final class RadioNet {
    private RadioNet() {}

    public interface Msg {
        void write(FriendlyByteBuf buf);
    }

    // ---------- Joueur → serveur ----------

    /**
     * Ajoute une chanson (recherche ou disque). {@code slot} : -1 pour une radio posée en {@code pos},
     * sinon la case d'inventaire de la radio portable.
     */
    public record AddEntry(BlockPos pos, int slot, QueueEntry entry, boolean playNow) implements Msg {
        public static AddEntry read(FriendlyByteBuf buf) {
            return new AddEntry(buf.readBlockPos(), buf.readVarInt(), QueueEntry.read(buf), buf.readBoolean());
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(pos);
            buf.writeVarInt(slot);
            entry.write(buf);
            buf.writeBoolean(playNow);
        }
    }

    /** Un bouton : suivant, pause, volume, radio en direct… */
    public record Control(BlockPos pos, int slot, String action, int value, String text) implements Msg {
        public static Control read(FriendlyByteBuf buf) {
            return new Control(buf.readBlockPos(), buf.readVarInt(), buf.readUtf(32), buf.readVarInt(), buf.readUtf(1024));
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeBlockPos(pos);
            buf.writeVarInt(slot);
            buf.writeUtf(action, 32);
            buf.writeVarInt(value);
            buf.writeUtf(text, 1024);
        }
    }

    // ---------- Serveur → joueur ----------

    /** Ce que le serveur autorise (envoyé à la connexion). */
    public record ServerInfo(boolean search, boolean stations, int maxRange) implements Msg {
        public static ServerInfo read(FriendlyByteBuf buf) {
            return new ServerInfo(buf.readBoolean(), buf.readBoolean(), buf.readVarInt());
        }

        @Override
        public void write(FriendlyByteBuf buf) {
            buf.writeBoolean(search);
            buf.writeBoolean(stations);
            buf.writeVarInt(maxRange);
        }
    }
}
