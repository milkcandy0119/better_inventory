package dev.skyblockshortcuts.ui;

import dev.skyblockshortcuts.config.ShortcutConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class SettingsScreen extends Screen {
    private final Screen parent;
    private int contentY, columnWidth, leftX, rightX;
    private static boolean extraVisible;
    private int titleClicks;
    public SettingsScreen(Screen parent) { super(Component.translatable("skyblockshortcuts.settings.title")); this.parent = parent; }
    @Override protected void init() {
        int y = extraVisible ? Math.max(0, (height - 225) / 2) : Math.max(12, (height - 190) / 2);
        columnWidth = Math.min(200, Math.max(100, (width - 30) / 2));
        leftX = width / 2 - columnWidth - 5;
        rightX = width / 2 + 5;
        contentY = y;
        var c = ShortcutConfig.get();
        addRenderableWidget(Button.builder(Component.translatable("skyblockshortcuts.settings.layout"), b -> minecraft.gui.setScreen(new HudLayoutScreen(this))).bounds(width / 2 - 100, y + 15, 200, 17).build());
        toggle(leftX, y + 48, "shortcuts", () -> c.shortcutsEnabled, value -> c.shortcutsEnabled = value);
        toggle(leftX, y + 66, "controls", () -> c.showShortcutControls, value -> c.showShortcutControls = value);
        toggle(leftX, y + 105, "lock", () -> c.slotLockEnabled, value -> c.slotLockEnabled = value);
        toggle(leftX, y + 123, "swap", () -> c.slotSwapEnabled, value -> c.slotSwapEnabled = value);
        toggle(rightX, y + 48, "pet", () -> c.petHudEnabled, value -> c.petHudEnabled = value);
        toggle(rightX, y + 82, "mining", () -> c.miningHudEnabled, value -> c.miningHudEnabled = value);
        toggle(rightX, y + 100, "mining_ring", () -> c.miningRingEnabled, value -> c.miningRingEnabled = value);
        toggle(rightX, y + 118, "mining_alert", () -> c.miningReadyAlert, value -> c.miningReadyAlert = value);
        addRenderableWidget(Button.builder(readySourceLabel(c.miningReadyFromTimer), b -> {
            c.miningReadyFromTimer = !c.miningReadyFromTimer;
            ShortcutConfig.save();
            b.setMessage(readySourceLabel(c.miningReadyFromTimer));
        }).bounds(rightX, y + 136, columnWidth, 17).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(width / 2 - 100, y + 162, 200, 20).build());
        if (extraVisible) {
            addRenderableWidget(Button.builder(extraLabel(c.extraEnabled), b -> {
                c.extraEnabled = !c.extraEnabled; ShortcutConfig.save(); b.setMessage(extraLabel(c.extraEnabled));
            }).bounds(width / 2 - 100, y + 184, 200, 17).build());
            addRenderableWidget(new AbstractSliderButton(width / 2 - 100, y + 202, 200, 17, volumeLabel(c.extraVolume), Math.max(0, Math.min(1, c.extraVolume))) {
                @Override protected void updateMessage() { setMessage(volumeLabel(value)); }
                @Override protected void applyValue() { c.extraVolume = value; ShortcutConfig.save(); }
            });
        }
    }
    private Component extraLabel(boolean enabled) { return Component.literal("通透mod：" + (enabled ? "開啟" : "關閉")); }
    private Component volumeLabel(double value) { return Component.literal("音量：" + Math.round(value * 100) + "%"); }
    private void toggle(int x, int y, String key, BooleanSupplier get, Consumer<Boolean> set) {
        addRenderableWidget(Button.builder(label(key, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean()); ShortcutConfig.save(); b.setMessage(label(key, get.getAsBoolean()));
        }).bounds(x, y, columnWidth, 17).build());
    }
    private Component label(String key, boolean enabled) { return Component.translatable("skyblockshortcuts.settings." + key, Component.translatable(enabled ? "options.on" : "options.off")); }
    private Component readySourceLabel(boolean timer) { return Component.translatable(timer ? "skyblockshortcuts.settings.mining_source_timer" : "skyblockshortcuts.settings.mining_source_chat"); }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        int halfTitle = (font.width(title) + 1) / 2;
        if (!extraVisible && event.button() == InputConstants.MOUSE_BUTTON_LEFT && event.x() >= width / 2 - halfTitle && event.x() <= width / 2 + halfTitle && event.y() >= contentY && event.y() < contentY + font.lineHeight) {
            if (++titleClicks >= 3) { extraVisible = true; rebuildWidgets(); }
            return true;
        }
        return super.mouseClicked(event, twice);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float delta) {
        g.centeredText(font, title, width / 2, contentY, 0xFFFFFFFF);
        category(g, "shortcuts", leftX, contentY + 38);
        category(g, "slots", leftX, contentY + 95);
        category(g, "pet", rightX, contentY + 38);
        category(g, "mining", rightX, contentY + 72);
        super.extractRenderState(g, x, y, delta);
    }

    private void category(GuiGraphicsExtractor g, String key, int x, int y) {
        Component text = Component.translatable("skyblockshortcuts.settings.category." + key);
        int center = x + columnWidth / 2;
        int halfText = (font.width(text) + 1) / 2;
        g.fill(x, y - 1, x + columnWidth, y + 10, 0xB0101920);
        g.fill(x, y + 4, Math.max(x, center - halfText - 6), y + 6, 0xFF40C9D4);
        g.fill(Math.min(x + columnWidth, center + halfText + 6), y + 4, x + columnWidth, y + 6, 0xFF40C9D4);
        g.centeredText(font, text, center, y, 0xFF8BEAF0);
    }
}
