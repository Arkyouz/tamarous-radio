package fr.tamarou.radio.fabric;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import fr.tamarou.radio.client.SettingsScreen;

/** Bouton des réglages dans Mod Menu, si le joueur l'a installé. */
public final class RadioModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsScreen::new;
    }
}
