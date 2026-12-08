package net.singularclient.ingame.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.singularclient.ingame.IngameConfig;

/**
 * Drag-and-drop HUD editor. Shows preview boxes for each HUD element; drag them to
 * reposition. Positions are saved when you leave the screen (Esc). Official Mojang names (26.2).
 */
public class HudEditorScreen extends Screen {
    private static final int FPS = 0, COORDS = 1, CPS = 2;
    private static final String[] PREVIEW = { "120 FPS", "XYZ 0 64 0", "8 CPS" };

    private final Screen parent;
    private int dragging = -1;
    private int offX, offY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("HUD Düzenle"));
        this.parent = parent;
    }

    private int getX(int id) {
        IngameConfig c = IngameConfig.get();
        return id == FPS ? c.fpsX : id == COORDS ? c.coordsX : c.cpsX;
    }

    private int getY(int id) {
        IngameConfig c = IngameConfig.get();
        return id == FPS ? c.fpsY : id == COORDS ? c.coordsY : c.cpsY;
    }

    private void setPos(int id, int x, int y) {
        IngameConfig c = IngameConfig.get();
        if (id == FPS) { c.fpsX = x; c.fpsY = y; }
        else if (id == COORDS) { c.coordsX = x; c.coordsY = y; }
        else { c.cpsX = x; c.cpsY = y; }
    }

    private int boxW(int id) { return this.font.width(PREVIEW[id]) + 4; }
    private int boxH() { return this.font.lineHeight + 4; }

    private boolean inside(int id, double mx, double my) {
        int x = getX(id) - 2, y = getY(id) - 2;
        return mx >= x && mx <= x + boxW(id) && my >= y && my <= y + boxH();
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        for (int id = 0; id < PREVIEW.length; id++) {
            int x = getX(id), y = getY(id);
            boolean hot = dragging == id || inside(id, mouseX, mouseY);
            context.fill(x - 2, y - 2, x - 2 + boxW(id), y - 2 + boxH(), hot ? 0x66A855F7 : 0x44000000);
            context.renderOutline(x - 2, y - 2, boxW(id), boxH(), hot ? 0xFFA855F7 : 0x55FFFFFF);
            context.drawString(this.font, PREVIEW[id], x, y, 0xFFFFFFFF);
        }
        context.drawCenteredString(this.font,
                Component.literal("Öğeleri sürükleyerek taşı · Esc ile kaydet"), this.width / 2, 10, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int id = PREVIEW.length - 1; id >= 0; id--) {
                if (inside(id, mouseX, mouseY)) {
                    dragging = id;
                    offX = (int) mouseX - getX(id);
                    offY = (int) mouseY - getY(id);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dX, double dY) {
        if (dragging >= 0) {
            int nx = Math.max(0, Math.min(this.width - 10, (int) mouseX - offX));
            int ny = Math.max(0, Math.min(this.height - 10, (int) mouseY - offY));
            setPos(dragging, nx, ny);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dX, dY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging >= 0) { dragging = -1; IngameConfig.get().save(); return true; }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        IngameConfig.get().save();
        this.minecraft.setScreen(parent);
    }
}
