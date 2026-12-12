# skymilk

<img src="docs/cover.gif" alt="skymilk animated cover" width="240">

English | [繁體中文](README.md)

## Features

- Add up to 32 customizable command shortcuts beside the inventory.
- Customize names, icons, commands and tooltip display; choose a fixed grid or freely draggable positions, and confirm before deleting.
- Use command suggestions, search Minecraft and SkyBlock item names, or use a player head as an icon.
- Lock player inventory slots to prevent movement and dropping, or bind a hotbar slot to an inventory or vanilla armor slot for quick swaps.
- Show the active pet, held item and experience; move and resize the display, and manage features in the settings.
- Show the mining ability cooldown while holding a pickaxe or drill, with an optional ready notification and sound.
- An independently toggleable hollow ring around the crosshair fills as the mining ability cools down.

## Usage

1. Install Minecraft: Java Edition 26.3, Fabric Loader 0.20.1 or newer, and [Fabric API](https://modrinth.com/mod/fabric-api) for 26.3.
2. Download the latest `skymilk-<version>.jar` from [Releases](https://github.com/milkcandy0119/SkyMilk/releases) and place it with Fabric API in the instance's `mods` folder. Do not use the `-sources.jar` file; remove the old mod JAR, including any `better-inventory` JAR, when updating.
3. Open your inventory and click **Edit**. Left-click an empty slot to add a shortcut or an existing button to edit it, right-click to delete, and drag to move or swap buttons. Enter a name, icon and command beginning with `/`, then select **Save & Done**.
   Turn off **Shortcut controls** in settings to hide the tooltip mode and Edit buttons while keeping your shortcuts usable. Press `O` in the inventory to edit; the controls temporarily reappear while editing. The key can be changed in Controls.
   In edit mode, use **Fixed / Free** to the left of Done to change layouts and confirm the change. Switching to free keeps the current positions; switching back compacts shortcuts into the fixed grid in their existing order. In free mode, right-click empty space outside the inventory to add a shortcut, left-drag to move it, scroll over it to resize it (0.5–3×), and right-click a shortcut to edit or delete it. Fixed-grid buttons keep their original size. The limit is 32. Some overlays drawn by other mods may not be detectable, so avoid overlapping them.
4. The icon field accepts Minecraft item IDs, SkyBlock item IDs, and player names such as `username:Notch`. If the instance has `skyblock-repo-cache/items.min.json`, its SkyBlock item names are searchable; otherwise searches are limited to registered items and items in your inventory. Command suggestions depend on the server.
5. Hover an occupied player-inventory slot and press `L` to lock or unlock it. Hold `L` and move from one slot to another, then release to bind them; tap a linked slot to unlink it. The key can be changed under **Controls → skymilk**.
6. Press `B` or open skymilk settings in Mod Menu to open mod settings, toggle the pet display, shortcuts, slot locks and swaps, or drag and scroll over the pet display in the HUD layout editor to move and resize it. The key is configurable in Controls. On Hypixel, open `/pets` and navigate to the active pet’s page to read its name, level, progress and held item. When the tab list has a Pet section, its server-provided name, held item and XP can update the display; timing depends on the server. Open the pet menu to read the actual icon and details. If `skyblock-repo-cache/pets.min.json` is available, a base portrait can be shown before opening the menu. Pets seen in the menu are cached for the current connection so a recognizable pet can show its item after switching. Unseen or ambiguous pets remain unknown. The cache clears on server or profile change; display data expires after five minutes without an update.
7. One bound slot must be in the hotbar; the other can be in the main inventory or a vanilla armor slot. Both slots must be unlocked, the cursor empty, and the armor slot must accept the item.
   One hotbar slot can be linked to multiple inventory or armor slots. With one link, Shift-left-click either slot; with multiple links, Shift-left-click the desired inventory or armor slot. Press `L` on a linked inventory slot to remove its link, or on the hotbar slot to remove all its links.
8. Toggle the mining HUD and ready alert under Mining in settings, and drag or scroll over the HUD in the layout editor to move or resize it. The timer uses skill-use messages, item lore, and the server's ready message. Switching skills preserves the cooldown of the skill that was used. The HUD is red while cooling down and green when ready. `~` marks an estimate and unconfirmed state displays Unknown. Enable Hypixel ability cooldown chat messages.
   The crosshair cooldown ring has its own toggle; the HUD layout editor is at the top of settings.
   Choose either Chat or Timer (Beta) as the ready source. Timer mode displays ready and sends the alert when the estimated countdown finishes, even if the server does not send a ready message. Unreflected cooldown reductions can make this estimate differ from the server; if no cooldown duration is available, it will not automatically become ready.

This locks **slots, not item UUIDs**; a slot cannot be locked and bound at the same time. Settings are scoped to the player and server, not individual SkyBlock profiles. Shift-click quick moves from unlocked slots are allowed unless they could fill a locked slot. Double-click collection remains blocked while any slot is locked. Client-side protection cannot prevent server- or other mod-driven changes.

Locking and movement/drop protection were tested in an isolated single-player world. Slot binding, swapping and other-mod compatibility have not been tested end to end; test with low-value items first. Follow the [Hypixel modification rules](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) when using mods.

## Screenshots

**Inventory shortcuts**

![Shortcut buttons beside the inventory](docs/screenshots/inventory.png)

**Edit mode**

![Inventory shortcut edit mode](docs/screenshots/edit-mode.png)

**Shortcut editor**

![Shortcut name, icon, and command editor](docs/screenshots/shortcut-editor.png)

**Command suggestions**

![Command completion suggestions](docs/screenshots/command-suggestions.png)

**SkyBlock item search**

![Searching SkyBlock items by name](docs/screenshots/item-search.png)

## Version history

- **1.11.0** — Update.

- **1.10.0** — Added the mining cooldown HUD, crosshair ring, ready alert, beta timer mode, and reorganized settings.

- **1.9.0** — Grouped settings, added an option to hide shortcut controls, and enabled multiple swap links per hotbar slot.

- **1.8.0** — Added fixed/free layout switching and freely movable, resizable inventory shortcuts.

- **1.7.2** — Added an animated cover and an in-game mod icon.

- **1.7.1** — Renamed the mod to skymilk while retaining existing settings.

- **1.7.0** — Added feature switches, a Mod Menu entry, a draggable and scroll-scalable HUD layout and a pet display.

- **1.6.1** — Fixed shift-click quick moves from unlocked slots when other slots are locked.
- **1.6.0** — Renamed the project to Better Inventory; added slot locking, colored bindings, quick swaps and sounds.
- **1.5.0** — Added player-head icons using `username:PlayerName`.
- **1.4.1** — Moved the tooltip mode button and shortened its English label.
- **1.4.0** — Separated the edit and tooltip mode buttons and saved the tooltip setting.
- **1.3.0** — Added selectable suggestion lists and SkyBlock item name search.
- **1.2.0** — Added shortcut dragging and command/item ID completion.
- **1.1.0** — Expanded to 32 slots and added in-inventory editing and deletion confirmation.
- **1.0.2** — Fixed a crash caused by duplicate settings-screen blur.
- **1.0.1** — Fixed an inventory screen mixin startup crash.
- **1.0.0** — Initial release with inventory command shortcuts and an editor.

Versions 1.0.0 and 1.0.1 have known crash issues; use the latest release.
