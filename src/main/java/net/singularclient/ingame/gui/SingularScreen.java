package net.singularclient.ingame.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.singularclient.ingame.IngameConfig;

/**
 * The Singular in-game menu (opened with Right Shift). Toggle HUD elements, cycle the
 * zoom FOV, and open the HUD editor. Built from vanilla widgets, official Mojang names (26.2).
 */
public class SingularScreen extends Screen {
    private static final int W = 220, H = 20, GAP = 24;

    public SingularScreen() {
        super(Component.literal("Singular HUD"));
    }

    @Override
    protected void init() {
        IngameConfig c = IngameConfig.get();
        int x = this.width / 2 - W / 2;
        int y = this.height / 2 - (GAP * 3);

        addRenderableWidget(Button.builder(Component.literal("FPS: " + onOff(c.showFps)), b -> {
            c.showFps = !c.showFps; c.save(); b.setMessage(Component.literal("FPS: " + onOff(c.showFps)));
        }).bounds(x, y, W, H).build());
        y += GAP;

        addRenderableWidget(Button.builder(Component.literal("Koordinatlar: " + onOff(c.showCoords)), b -> {
            c.showCoords = !c.showCoords; c.save(); b.setMessage(Component.literal("Koordinatlar: " + onOff(c.showCoords)));
        }).bounds(x, y, W, H).build());
        y += GAP;

        addRenderableWidget(Button.builder(Component.literal("CPS: " + onOff(c.showCps)), b -> {
            c.showCps = !c.showCps; c.save(); b.setMessage(Component.literal("CPS: " + onOff(c.showCps)));
        }).bounds(x, y, W, H).build());
        y += GAP;

        addRenderableWidget(Button.builder(Component.literal("Zoom FOV: " + c.zoomFov), b -> {
            c.zoomFov = c.zoomFov >= 60 ? 20 : c.zoomFov + 10; c.save(); b.setMessage(Component.literal("Zoom FOV: " + c.zoomFov));
        }).bounds(x, y, W, H).build());
        y += GAP;

        addRenderableWidget(Button.builder(Component.literal("HUD Düzenle…"), b ->
                this.minecraft.setScreen(new HudEditorScreen(this))).bounds(x, y, W, H).build());
        y += GAP;

        addRenderableWidget(Button.builder(Component.literal("Kapat"), b -> this.onClose()).bounds(x, y, W, H).build());
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredString(this.font, Component.literal("§dSINGULAR§r HUD"),
                this.width / 2, this.height / 2 - (GAP * 3) - 24, 0xFFFFFF);
    }

    private static String onOff(boolean b) { return b ? "Açık" : "Kapalı"; }
}
