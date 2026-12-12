package dev.skyblockshortcuts.hud;

import dev.skyblockshortcuts.config.ShortcutConfig;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class ExtraHud {
    private static final long TIMEOUT = 3000;
    private static final int MAX_PICTURES = 10;
    private static final Identifier SOUND = Identifier.fromNamespaceAndPath("skyblockshortcuts", "extra");
    private static final Identifier[] FRAMES = new Identifier[27];
    private static final List<Picture> PICTURES = new ArrayList<>();
    private static final Map<BlockPos, Target> TARGETS = new HashMap<>();
    private static final Map<BlockPos, Long> RECENT_BREAKS = new HashMap<>();
    private static int combo;
    private static long lastAction;
    private static long tintStart;
    private static int tintFrom, tintTo;
    private static Object previousLevel;
    private static Loop music;
    private record Picture(float x, float y, float size, float angle, long created) {}
    private record Target(BlockState state, long time) {}
    private ExtraHud() {}

    public static void register() {
        for (int i = 0; i < FRAMES.length; i++) FRAMES[i] = Identifier.fromNamespaceAndPath("skyblockshortcuts", String.format(java.util.Locale.ROOT, "textures/extra/frame_%02d.png", i));
        ClientPlayerBlockBreakEvents.AFTER.register((level, player, pos, state) -> mined(pos));
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("skyblockshortcuts", "extra_hud"), (g, tick) -> render(g));
    }

    private static boolean onHypixel(Minecraft mc) {
        var server = mc.getCurrentServer();
        if (server == null) return false;
        String host = server.ip.toLowerCase(Locale.ROOT).split(":", 2)[0];
        return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
    }

    /** Records a block the player is actively mining, without affecting the mining operation. */
    public static void observeMiningTarget(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (!ShortcutConfig.get().extraEnabled || mc.level == null || mc.player == null || !onHypixel(mc)) return;
        BlockState state = mc.level.getBlockState(pos);
        if (state.isAir() || state.is(Blocks.BEDROCK)) return;
        TARGETS.put(pos.immutable(), new Target(state, System.currentTimeMillis()));
    }

    /** Correlates server-side mining replacements with recently mined player targets. */
    public static void observeServerBlock(BlockPos pos, BlockState state) {
        Minecraft mc = Minecraft.getInstance();
        if (!ShortcutConfig.get().extraEnabled || mc.level == null || !onHypixel(mc)) return;
        Target target = TARGETS.get(pos);
        if (target == null || System.currentTimeMillis() - target.time() > 2000 || target.state().getBlock() == state.getBlock()) return;
        if (!state.isAir() && !state.is(Blocks.BEDROCK) && !state.is(Blocks.POLISHED_DIORITE)) return;
        mined(pos);
    }

    private static void mined(BlockPos pos) {
        if (!ShortcutConfig.get().extraEnabled) return;
        long now = System.currentTimeMillis();
        TARGETS.remove(pos);
        Long previous = RECENT_BREAKS.put(pos.immutable(), now);
        if (previous != null && now - previous < 500) return;
        hit();
    }

    private static void hit() {
        Minecraft mc = Minecraft.getInstance();
        if (!ShortcutConfig.get().extraEnabled || mc.player == null || mc.level == null) return;
        long now = System.currentTimeMillis();
        if (combo != 0 && now - lastAction >= TIMEOUT) reset(mc);
        lastAction = now;
        combo++;
        if (combo == 10) {
            tintFrom = randomColor(); tintTo = randomColor(); tintStart = now;
            music = new Loop();
            mc.getSoundManager().play(music);
        }
        if (combo > 10 && combo % 5 == 0) {
            var r = ThreadLocalRandom.current();
            if (PICTURES.size() >= MAX_PICTURES) PICTURES.remove(0);
            PICTURES.add(new Picture((float)r.nextDouble(0.12, 0.88), (float)r.nextDouble(0.12, 0.82),
                    (float)r.nextDouble(0.12, 0.30), (float)r.nextDouble(-Math.PI, Math.PI), now));
        }
    }

    public static void tick(Minecraft mc) {
        if (mc.level != previousLevel) { reset(mc); TARGETS.clear(); RECENT_BREAKS.clear(); previousLevel = mc.level; }
        long now = System.currentTimeMillis();
        TARGETS.values().removeIf(target -> now - target.time() > 2000);
        RECENT_BREAKS.values().removeIf(time -> now - time > 2000);
        if (combo > 0 && (!ShortcutConfig.get().extraEnabled || mc.player == null || mc.level == null || System.currentTimeMillis() - lastAction >= TIMEOUT)) reset(mc);
    }
    private static void reset(Minecraft mc) {
        combo = 0; lastAction = 0; PICTURES.clear();
        if (music != null) { mc.getSoundManager().stop(music); music = null; }
    }
    private static void render(GuiGraphicsExtractor g) {
        if (!ShortcutConfig.get().extraEnabled || combo == 0) return;
        long now = System.currentTimeMillis();
        if (combo >= 10) {
            if (now - tintStart >= 1800) { tintFrom = tintTo; tintTo = randomColor(); tintStart = now; }
            double t = Math.max(0, Math.min(1, (now - tintStart) / 1800.0));
            t = t * t * (3 - 2 * t);
            int red = blend(tintFrom >> 16 & 255, tintTo >> 16 & 255, t);
            int green = blend(tintFrom >> 8 & 255, tintTo >> 8 & 255, t);
            int blue = blend(tintFrom & 255, tintTo & 255, t);
            g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0x35000000 | red << 16 | green << 8 | blue);
        }
        for (Picture picture : PICTURES) {
            int frame = (int)((now - picture.created()) / 100 % FRAMES.length);
            int size = Math.max(24, Math.round(g.guiHeight() * picture.size()));
            g.pose().pushMatrix();
            g.pose().translate(g.guiWidth() * picture.x(), g.guiHeight() * picture.y());
            g.pose().rotate(picture.angle());
            g.blit(RenderPipelines.GUI_TEXTURED, FRAMES[frame], -size / 2, -size / 2, 0, 0, size, size, 256, 256, 256, 256);
            g.pose().popMatrix();
        }
        g.pose().pushMatrix();
        g.pose().translate(g.guiWidth() / 2.0f, g.guiHeight() / 2.0f + 30);
        g.pose().scale(1.5f);
        g.centeredText(Minecraft.getInstance().font, Component.literal(combo + " 連擊"), 0, 0, 0xFFFFD955);
        g.pose().popMatrix();
    }

    private static int randomColor() {
        return java.awt.Color.HSBtoRGB(ThreadLocalRandom.current().nextFloat(), 0.8f, 1.0f);
    }
    private static int blend(int from, int to, double t) { return (int)Math.round(from + (to - from) * t); }

    private static final class Loop extends AbstractTickableSoundInstance {
        Loop() {
            super(SoundEvent.createVariableRangeEvent(SOUND), SoundSource.MASTER, SoundInstance.createUnseededRandom());
            looping = true; relative = true; attenuation = SoundInstance.Attenuation.NONE;
            volume = (float)Math.max(0, Math.min(1, ShortcutConfig.get().extraVolume));
        }
        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() { volume = (float)Math.max(0, Math.min(1, ShortcutConfig.get().extraVolume)); }
    }
}
