package net.singularclient.ingame.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.singularclient.ingame.IngameConfig;

/**
 * The Singular in-game menu (opened with Right Shift). Toggle HUD elements, cycle the
 * zoom FOV, and open the HUD editor. Lightweight, built from vanilla widgets.
 */
public class SingularScreen extends Screen {
    private static final int W = 220, H = 20, GAP = 24;

    public SingularScreen() {
        super(Text.literal("Singular HUD"));
    }

    @Override
    protected void init() {
        IngameConfig c = IngameConfig.get();
        int x = this.width / 2 - W / 2;
        int y = this.height / 2 - (GAP * 3);

        addDrawableChild(ButtonWidget.builder(Text.literal("FPS: " + onOff(c.showFps)), b -> {
            c.showFps = !c.showFps; c.save(); b.setMessage(Text.literal("FPS: " + onOff(c.showFps)));
        }).dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Koordinatlar: " + onOff(c.showCoords)), b -> {
            c.showCoords = !c.showCoords; c.save(); b.setMessage(Text.literal("Koordinatlar: " + onOff(c.showCoords)));
        }).dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("CPS: " + onOff(c.showCps)), b -> {
            c.showCps = !c.showCps; c.save(); b.setMessage(Text.literal("CPS: " + onOff(c.showCps)));
        }).dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Zoom FOV: " + c.zoomFov), b -> {
            c.zoomFov = c.zoomFov >= 60 ? 20 : c.zoomFov + 10; c.save(); b.setMessage(Text.literal("Zoom FOV: " + c.zoomFov));
        }).dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("HUD Düzenle…"), b ->
                this.client.setScreen(new HudEditorScreen(this))).dimensions(x, y, W, H).build());
        y += GAP;

        addDrawableChild(ButtonWidget.builder(Text.literal("Kapat"), b -> this.close()).dimensions(x, y, W, H).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("§dSINGULAR§r HUD"),
                this.width / 2, this.height / 2 - (GAP * 3) - 24, 0xFFFFFF);
    }

    private static String onOff(boolean b) { return b ? "Açık" : "Kapalı"; }
}
