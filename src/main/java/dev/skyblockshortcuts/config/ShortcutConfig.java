package dev.skyblockshortcuts.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.skyblockshortcuts.SkyBlockShortcutsClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class ShortcutConfig {
    public static final int MAX_SHORTCUTS = 32;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("skyblock-shortcuts.json");
    private static ShortcutConfig instance = new ShortcutConfig();

    public boolean petHudEnabled = true;
    public boolean shortcutsEnabled = true;
    public boolean showShortcutControls = true;
    public boolean shortcutFreeLayout = false;
    public boolean slotLockEnabled = true;
    public boolean slotSwapEnabled = true;
    public boolean miningHudEnabled = true;
    public boolean miningRingEnabled = true;
    public boolean miningReadyAlert = true;
    public boolean miningReadyFromTimer = false;
    public boolean extraEnabled = false;
    public double extraVolume = 0.5;
    public double miningHudScale = 1.0;
    public double miningHudX = 0.40;
    public double miningHudY = 0.65;
    public double petHudScale = 1.0;
    public double petHudX = 0.65;
    public double petHudY = 0.80;

    public List<ShortcutEntry> shortcuts = new ArrayList<>();
    public enum TooltipMode { BOTH, NAME, COMMAND }
    public TooltipMode tooltipMode = TooltipMode.BOTH;

    public TooltipMode tooltipMode() {
        return tooltipMode == null ? TooltipMode.BOTH : tooltipMode;
    }

    public void cycleTooltipMode() {
        tooltipMode = switch (tooltipMode()) {
            case BOTH -> TooltipMode.NAME;
            case NAME -> TooltipMode.COMMAND;
            case COMMAND -> TooltipMode.BOTH;
        };
    }

    public static ShortcutConfig get() {
        return instance;
    }

    public ShortcutEntry at(int slot) {
        return slot < shortcuts.size() ? shortcuts.get(slot) : null;
    }

    public void set(int slot, ShortcutEntry entry) {
        while (shortcuts.size() <= slot) shortcuts.add(null);
        shortcuts.set(slot, entry);
    }

    public int firstAvailableSlot() {
        for (int i = 0; i < MAX_SHORTCUTS; i++) if (at(i) == null) return i;
        return -1;
    }

    /** Converts only the layout; no shortcut entries are deleted. */
    public boolean switchShortcutLayout(boolean free) {
        if (shortcutFreeLayout == free) return true;
        if (free) ShortcutLayout.toFree(shortcuts);
        else {
            List<ShortcutEntry> ordered = ShortcutLayout.toFixed(shortcuts);
            if (ordered == null) return false;
            shortcuts = ordered;
        }
        shortcutFreeLayout = free;
        return true;
    }

    public static void load() {
        if (!Files.exists(PATH)) {
            instance.shortcuts.add(new ShortcutEntry("Hub", "minecraft:ender_pearl", "/warp hub"));
            save();
            return;
        }
        try {
            instance = GSON.fromJson(Files.readString(PATH, StandardCharsets.UTF_8), ShortcutConfig.class);
            if (instance == null || instance.shortcuts == null) instance = new ShortcutConfig();
        } catch (Exception exception) {
            SkyBlockShortcutsClient.LOGGER.warning("Could not read skyblock-shortcuts.json: " + exception.getMessage());
            instance = new ShortcutConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            SkyBlockShortcutsClient.LOGGER.warning("Could not save skyblock-shortcuts.json: " + exception.getMessage());
        }
    }
}
