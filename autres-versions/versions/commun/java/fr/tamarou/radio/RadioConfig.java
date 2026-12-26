package fr.tamarou.radio;

/** Réglages : une partie pour chaque joueur, une pour les admins du serveur. Le loader fournit le fichier. */
public final class RadioConfig {
    public enum Who { EVERYONE, OWNER_AND_OPS, OPS }

    public interface Setting<T> {
        T get();

        /** Change le réglage et l'enregistre dans le fichier. */
        void set(T value);
    }

    // Joueur
    public static Setting<Boolean> HEAR_RADIOS;
    public static Setting<Integer> VOLUME;
    public static Setting<Boolean> SHOW_NOW_PLAYING;
    public static Setting<Boolean> MUTE_MUSIC_NEAR_RADIO;

    // Serveur
    public static Setting<Boolean> ALLOW_SEARCH;
    public static Setting<Boolean> ALLOW_STATIONS;
    public static Setting<Who> WHO_CAN_PLACE;
    public static Setting<Who> WHO_CAN_CONTROL;
    public static Setting<Integer> MAX_RANGE;
    public static Setting<Integer> MAX_QUEUE_PER_PLAYER;

    private RadioConfig() {}
}
