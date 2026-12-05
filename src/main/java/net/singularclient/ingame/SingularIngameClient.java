package net.singularclient.ingame;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.singularclient.ingame.gui.SingularScreen;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Entry point for the Singular in-game mod. Fabric-API only (no mixins) so it is as
 * portable across Minecraft versions as possible. Registers key binds, tracks clicks
 * for the CPS counter, applies the zoom, draws the HUD, and opens the config menu.
 *
 * Default keys: Right Shift = open the Singular menu, C = zoom.
 *
 * NOTE: This is a working scaffold compiled by GitHub Actions. If a build fails, API
 * names (HudRenderCallback, getFov, Screen signatures) may differ for your Minecraft
 * version — check https://fabricmc.net/develop.
 */
public class SingularIngameClient implements ClientModInitializer {
    public static final String MOD_ID = "singular-ingame";
    private static final String CATEGORY = "category.singular-ingame";

    private KeyBinding menuKey;
    private KeyBinding zoomKey;

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private boolean prevLeftDown = false;
    private int lastFov = -1;

    @Override
    public void onInitializeClient() {
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.singular-ingame.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.singular-ingame.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
        HudRenderCallback.EVENT.register((context, tickCounter) -> HudOverlay.render(context, currentCps()));
    }

    private void onEndTick(MinecraftClient mc) {
        // Open the Singular menu (only while in-game with no screen open).
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null && mc.player != null) mc.setScreen(new SingularScreen());
        }

        // CPS: count left-button rising edges via GLFW (does not steal attack input).
        if (mc.getWindow() != null) {
            boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down && !prevLeftDown) leftClicks.addLast(System.currentTimeMillis());
            prevLeftDown = down;
        }
        long cutoff = System.currentTimeMillis() - 1000L;
        while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) leftClicks.removeFirst();

        // Zoom while the key is held.
        if (mc.options != null) {
            boolean zooming = zoomKey.isPressed() && mc.player != null && mc.currentScreen == null;
            int cur = mc.options.getFov().getValue();
            if (zooming) {
                if (lastFov < 0) lastFov = cur;
                int target = IngameConfig.get().zoomFov;
                if (cur != target) mc.options.getFov().setValue(target);
            } else if (lastFov >= 0) {
                mc.options.getFov().setValue(lastFov);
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
