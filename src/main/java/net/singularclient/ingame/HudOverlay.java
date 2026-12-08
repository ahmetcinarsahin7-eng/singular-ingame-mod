package net.singularclient.ingame;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** Draws each enabled HUD element at its configured position (official Mojang names, 26.2). */
public final class HudOverlay {
    static final int COLOR = 0xFFFFFFFF; // opaque white (ARGB)

    private HudOverlay() {}

    public static void render(GuiGraphics context, int cps) {
        IngameConfig c = IngameConfig.get();
        if (!c.hudEnabled) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.options == null) return;
        if (mc.options.hideGui) return; // respect F1
        if (mc.getDebugOverlay() != null && mc.getDebugOverlay().showDebugScreen()) return; // don't overlap F3

        if (c.showFps) context.drawString(mc.font, fpsText(mc), c.fpsX, c.fpsY, COLOR);
        if (c.showCoords) context.drawString(mc.font, coordsText(mc), c.coordsX, c.coordsY, COLOR);
        if (c.showCps) context.drawString(mc.font, cps + " CPS", c.cpsX, c.cpsY, COLOR);
    }

    static String fpsText(Minecraft mc) { return mc.getFps() + " FPS"; }
    static String coordsText(Minecraft mc) {
        return String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
    }
}
