package net.singularclient.ingame;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.singularclient.ingame.gui.SingularScreen;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Entry point for the Singular in-game mod. Fabric-API only (no mixins). Built for
 * Minecraft 26.2, which ships UNOBFUSCATED, so this uses the official Mojang names.
 * Registers key binds, tracks clicks for the CPS counter, applies the zoom, draws the
 * HUD, and opens the config menu.
 *
 * Default keys: Right Shift = open the Singular menu, C = zoom.
 */
public class SingularIngameClient implements ClientModInitializer {
    public static final String MOD_ID = "singular-ingame";
    private static final String CATEGORY = "category.singular-ingame";

    private KeyMapping menuKey;
    private KeyMapping zoomKey;

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private boolean prevLeftDown = false;
    private int lastFov = -1;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.singular-ingame.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.singular-ingame.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> HudOverlay.render(context, currentCps()));
    }

    private void onEndTick(Minecraft mc) {
        // Open the Singular menu (only while in-game with no screen open).
        while (menuKey.consumeClick()) {
            if (mc.screen == null && mc.player != null) mc.setScreen(new SingularScreen());
        }

        // CPS: count left-button rising edges via GLFW (does not steal attack input).
        if (mc.getWindow() != null) {
            boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down && !prevLeftDown) leftClicks.addLast(System.currentTimeMillis());
            prevLeftDown = down;
        }
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) leftClicks.removeFirst();

        // Zoom while the key is held.
        if (mc.options != null) {
            boolean zooming = zoomKey.isDown() && mc.player != null && mc.screen == null;
            int cur = mc.options.fov().get();
            if (zooming) {
                if (lastFov < 0) lastFov = cur;
                int target = IngameConfig.get().zoomFov;
                if (cur != target) mc.options.fov().set(target);
            } else if (lastFov >= 0) {
                mc.options.fov().set(lastFov);
                lastFov = -1;
            }
        }
    }

    private int currentCps() {
        long cutoff = System.currentTimeMillis() - 1000L;
        int n = 0;
        for (long t : leftClicks) if (t >= cutoff) n++;
        return n;
    }
}
