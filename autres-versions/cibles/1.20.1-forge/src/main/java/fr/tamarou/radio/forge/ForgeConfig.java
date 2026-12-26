package fr.tamarou.radio.forge;

import fr.tamarou.radio.RadioConfig;
import fr.tamarou.radio.RadioConfig.Who;
import net.minecraftforge.common.ForgeConfigSpec;

/** Les fichiers de réglages de Forge : mêmes noms et mêmes valeurs que la version NeoForge. */
final class ForgeConfig {
    static final ForgeConfigSpec CLIENT;
    static final ForgeConfigSpec SERVER;

    static {
        ForgeConfigSpec.Builder c = new ForgeConfigSpec.Builder();
        RadioConfig.HEAR_RADIOS = wrap(c.comment("Hear radios placed in the world").define("hearRadios", true));
        RadioConfig.VOLUME = wrap(c.comment("Volume of all radios, in percent (on top of the Jukebox/Note Blocks slider)").defineInRange("volume", 80, 0, 100));
        RadioConfig.SHOW_NOW_PLAYING = wrap(c.comment("Show the song name above the hotbar when a new song starts").define("showNowPlaying", true));
        RadioConfig.MUTE_MUSIC_NEAR_RADIO = wrap(c.comment("Stop the Minecraft background music while you hear a radio").define("muteMusicNearRadio", true));
        CLIENT = c.build();

        ForgeConfigSpec.Builder s = new ForgeConfigSpec.Builder();
        RadioConfig.ALLOW_SEARCH = wrap(s.comment("Allow the song search (Spotify / Deezer links and titles)").define("allowSearch", true));
        RadioConfig.ALLOW_STATIONS = wrap(s.comment("Allow live web radios").define("allowStations", true));
        RadioConfig.WHO_CAN_PLACE = wrap(s.comment("Who can place a radio").defineEnum("whoCanPlace", Who.EVERYONE));
        RadioConfig.WHO_CAN_CONTROL = wrap(s.comment("Who can change what a radio plays. OWNER_AND_OPS: the player who placed it, and operators")
                .defineEnum("whoCanControl", Who.EVERYONE));
        RadioConfig.MAX_RANGE = wrap(s.comment("Maximum range of a radio, in blocks").defineInRange("maxRange", 48, 8, 128));
        RadioConfig.MAX_QUEUE_PER_PLAYER = wrap(s.comment("Maximum songs one player can have waiting in a radio's queue").defineInRange("maxQueuePerPlayer", 5, 1, 100));
        SERVER = s.build();
    }

    private ForgeConfig() {}

    private static <T> RadioConfig.Setting<T> wrap(ForgeConfigSpec.ConfigValue<T> v) {
        return new RadioConfig.Setting<>() {
            @Override
            public T get() {
                return v.get();
            }

            @Override
            public void set(T value) {
                v.set(value);
                v.save();
            }
        };
    }
}
