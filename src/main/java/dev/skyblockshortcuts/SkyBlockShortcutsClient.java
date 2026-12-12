package dev.skyblockshortcuts;

import dev.skyblockshortcuts.config.ShortcutConfig;
import dev.skyblockshortcuts.locks.LockControls;
import dev.skyblockshortcuts.hud.PetHud;
import dev.skyblockshortcuts.hud.MiningHud;
import dev.skyblockshortcuts.hud.ExtraHud;
import dev.skyblockshortcuts.ui.SettingsScreen;
import dev.skyblockshortcuts.ui.FreeShortcutControls;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.logging.Logger;

public final class SkyBlockShortcutsClient implements ClientModInitializer {
    public static final String MOD_ID = "skyblockshortcuts";
    public static final Logger LOGGER = Logger.getLogger("skymilk");
    private static KeyMapping openEditor;
    private static KeyMapping openSettings;
    public static boolean editing;

    @Override
    public void onInitializeClient() {
        ShortcutConfig.load();
        SkyBlockItemCatalog.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        LockControls.register(category);
        FreeShortcutControls.register();
        PetHud.register();
        MiningHud.register();
        ExtraHud.register();
        openSettings = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.skyblockshortcuts.settings", InputConstants.KEY_B, category));
        openEditor = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skyblockshortcuts.open_editor",
                InputConstants.KEY_O,
                category
        ));

        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen)) return;
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) -> {
                if (!ShortcutConfig.get().shortcutsEnabled || s.isInputCaptured() || !openEditor.matches(event)) return true;
                openEditor();
                return false;
            });
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PetHud.tick(client);
            MiningHud.tick(client);
            ExtraHud.tick(client);
            while (openSettings.consumeClick()) {
                if (client.gui.screen() == null) client.gui.setScreen(new SettingsScreen(null));
            }
        });
    }

    public static void openEditor() {
        Minecraft client = Minecraft.getInstance();
        if (ShortcutConfig.get().shortcutsEnabled && client.gui.screen() instanceof InventoryScreen screen) {
            editing = !editing;
            client.gui.setScreen(screen);
        }
    }

    public static Component title() {
        return Component.literal("skymilk");
    }
}
