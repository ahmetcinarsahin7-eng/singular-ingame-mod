package net.singularclient.ingame;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Settings for the in-game mod, saved as JSON under the game's config folder
 * (config/singular-ingame.json). Minecraft already ships GSON, so no extra dependency.
 */
public class IngameConfig {
    public boolean hudEnabled = true;
    public boolean showFps = true;
    public boolean showCoords = true;
    public boolean showCps = true;
    /** FOV used while the zoom key is held. */
    public int zoomFov = 30;

    // HUD element positions (top-left corner, in GUI pixels).
    public int fpsX = 4,    fpsY = 4;
    public int coordsX = 4, coordsY = 16;
    public int cpsX = 4,    cpsY = 28;

    private static IngameConfig instance;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("singular-ingame.json");
    }

    public static IngameConfig get() {
        if (instance == null) instance = load();
        return instance;
    }

    public static IngameConfig load() {
        try {
            Path p = path();
            if (Files.exists(p)) {
                IngameConfig c = GSON.fromJson(Files.readString(p), IngameConfig.class);
                if (c != null) return c;
            }
        } catch (Exception ignored) {}
        return new IngameConfig();
    }

    public void save() {
        try {
            Path p = path();
            Files.createDirectories(p.getParent());
            Files.writeString(p, GSON.toJson(this));
        } catch (Exception ignored) {}
    }
}
