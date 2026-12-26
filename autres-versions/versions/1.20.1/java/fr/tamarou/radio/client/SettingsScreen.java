package fr.tamarou.radio.client;

import fr.tamarou.radio.RadioConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Les réglages du joueur (bouton « Config » de la liste des mods). Ceux du serveur sont dans son fichier. */
public final class SettingsScreen extends Screen {
    private static final int W = 260;
    private final Screen parent;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("radio.configuration.title"));
        this.parent = parent;
    }

    private static Component name(String key) {
        return Component.translatable("radio.configuration." + key);
    }

    @Override
    protected void init() {
        int x = (width - W) / 2, y = height / 2 - 60;
        toggle(x, y, "hearRadios", RadioConfig.HEAR_RADIOS);
        addRenderableWidget(new AbstractSliderButton(x, y + 24, W, 20, Component.empty(), RadioConfig.VOLUME.get() / 100.0) {
            { updateMessage(); }

            private int percent() {
                return (int) Math.round(value * 100);
            }

            @Override
            protected void updateMessage() {
                setMessage(CommonComponents.optionNameValue(name("volume"), Component.literal(percent() + " %")));
            }

            @Override
            protected void applyValue() {
                RadioConfig.VOLUME.set(percent());
            }
        });
        toggle(x, y + 48, "showNowPlaying", RadioConfig.SHOW_NOW_PLAYING);
        toggle(x, y + 72, "muteMusicNearRadio", RadioConfig.MUTE_MUSIC_NEAR_RADIO);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds(x + 30, y + 106, W - 60, 20).build());
    }

    private void toggle(int x, int y, String key, RadioConfig.Setting<Boolean> s) {
        addRenderableWidget(CycleButton.onOffBuilder(s.get()).create(x, y, W, 20, name(key), (b, v) -> s.set(v)));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partial);
        g.drawCenteredString(font, title, width / 2, height / 2 - 84, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
