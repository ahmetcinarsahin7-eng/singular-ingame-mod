package net.singularclient.ingame;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/** Draws each enabled HUD element at its configured position. */
public final class HudOverlay {
    static final int COLOR = 0xFFFFFFFF; // opaque white (ARGB)

    private HudOverlay() {}

    public static void render(DrawContext context, int cps) {
        IngameConfig c = IngameConfig.get();
        if (!c.hudEnabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null || mc.options == null) return;
        if (mc.options.hudHidden) return; // respect F1
        if (mc.getDebugHud() != null && mc.getDebugHud().shouldShowDebugHud()) return; // don't overlap F3

        if (c.showFps) context.drawTextWithShadow(mc.textRenderer, fpsText(mc), c.fpsX, c.fpsY, COLOR);
        if (c.showCoords) context.drawTextWithShadow(mc.textRenderer, coordsText(mc), c.coordsX, c.coordsY, COLOR);
        if (c.showCps) context.drawTextWithShadow(mc.textRenderer, cps + " CPS", c.cpsX, c.cpsY, COLOR);
    }

    static String fpsText(MinecraftClient mc) { return mc.getCurrentFps() + " FPS"; }
    static String coordsText(MinecraftClient mc) {
        return String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
    }
}
