package fr.tamarou.radio.fabric;

import fr.tamarou.radio.RadioConfig;
import fr.tamarou.radio.RadioConfig.Who;
import fr.tamarou.radio.RadioMod;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Function;

/**
 * Fabric n'a pas de système de réglages : deux petits fichiers, config/radio-client.properties et
 * config/radio-server.properties, avec les mêmes noms et les mêmes valeurs que sur Forge et NeoForge.
 */
final class FabricConfig {
    private final Path file;
    private final Properties read = new Properties();
    private final List<Entry<?>> entries = new ArrayList<>();

    private FabricConfig(String name) {
        file = RadioMod.configDir.resolve(name);
        if (Files.isRegularFile(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                read.load(r);
            } catch (IOException | IllegalArgumentException e) {
                RadioMod.LOGGER.warn("Réglages illisibles, valeurs d'origine utilisées : {}", file, e);
            }
        }
    }

    static void loadClient() {
        FabricConfig c = new FabricConfig("radio-client.properties");
        RadioConfig.HEAR_RADIOS = c.bool("hearRadios", true, "Hear radios placed in the world");
        RadioConfig.VOLUME = c.number("volume", 80, 0, 100, "Volume of all radios, in percent (on top of the Jukebox/Note Blocks slider)");
        RadioConfig.SHOW_NOW_PLAYING = c.bool("showNowPlaying", true, "Show the song name above the hotbar when a new song starts");
        RadioConfig.MUTE_MUSIC_NEAR_RADIO = c.bool("muteMusicNearRadio", true, "Stop the Minecraft background music while you hear a radio");
        c.save();
    }

    static void loadServer() {
        FabricConfig c = new FabricConfig("radio-server.properties");
        RadioConfig.ALLOW_SEARCH = c.bool("allowSearch", true, "Allow the song search (Spotify / Deezer links and titles)");
        RadioConfig.ALLOW_STATIONS = c.bool("allowStations", true, "Allow live web radios");
        RadioConfig.WHO_CAN_PLACE = c.who("whoCanPlace", "Who can place a radio: EVERYONE or OPS");
        RadioConfig.WHO_CAN_CONTROL = c.who("whoCanControl",
                "Who can change what a radio plays: EVERYONE, OWNER_AND_OPS (the player who placed it, and operators) or OPS");
        RadioConfig.MAX_RANGE = c.number("maxRange", 48, 8, 128, "Maximum range of a radio, in blocks (8 to 128)");
        RadioConfig.MAX_QUEUE_PER_PLAYER = c.number("maxQueuePerPlayer", 5, 1, 100, "Maximum songs one player can have waiting in a radio's queue (1 to 100)");
        c.save();
    }

    private RadioConfig.Setting<Boolean> bool(String key, boolean def, String comment) {
        return add(key, def, comment, s -> switch (s.toLowerCase(Locale.ROOT)) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(s);
        });
    }

    private RadioConfig.Setting<Integer> number(String key, int def, int min, int max, String comment) {
        return add(key, def, comment, s -> Math.max(min, Math.min(max, Integer.parseInt(s))));
    }

    private RadioConfig.Setting<Who> who(String key, String comment) {
        return add(key, Who.EVERYONE, comment, s -> Who.valueOf(s.toUpperCase(Locale.ROOT)));
    }

    private <T> Entry<T> add(String key, T def, String comment, Function<String, T> parse) {
        T value = def;
        String s = read.getProperty(key);
        if (s != null) {
            try {
                value = parse.apply(s.trim());
            } catch (IllegalArgumentException e) {
                RadioMod.LOGGER.warn("Réglage {} incompris ({}), valeur d'origine : {}", key, s, def);
            }
        }
        Entry<T> e = new Entry<>(key, comment, value);
        entries.add(e);
        return e;
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Entry<?> e : entries) {
            lines.add("# " + e.comment);
            lines.add(e.key + "=" + e.value);
            lines.add("");
        }
        try {
            Files.createDirectories(file.getParent());
            Files.write(file, lines);
        } catch (IOException e) {
            RadioMod.LOGGER.warn("Réglages impossibles à enregistrer : {}", file, e);
        }
    }

    private final class Entry<T> implements RadioConfig.Setting<T> {
        private final String key, comment;
        private volatile T value;

        Entry(String key, String comment, T value) {
            this.key = key;
            this.comment = comment;
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public void set(T v) {
            value = v;
            save();
        }
    }
}
