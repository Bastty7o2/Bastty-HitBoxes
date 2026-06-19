package net.bastty.hitboxes.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BasttyHitboxesConfig {
    public static BasttyHitboxesConfig INSTANCE = new BasttyHitboxesConfig();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("bastty-hitboxes.json");

    public boolean enabled = true;

    /**
     * Recolours the vanilla F3+B hitboxes.
     */
    public boolean recolourVanillaHitboxes = true;

    /**
     * Renders Bastty hitboxes even when vanilla F3+B is off.
     * This uses the same vanilla Debug/Gizmo box system, but the mod calls it itself.
     */
    public boolean alwaysShowHitboxes = false;

    /**
     * Only render Bastty's custom always-on boxes for players.
     */
    public boolean playersOnly = true;

    /**
     * Thickness used by DrawStyle.stroked(colour, thickness).
     * Vanilla is usually 1.0.
     */
    public float hitboxThickness = 2.0f;

    public boolean cacheFallback = true;
    public boolean fuzzyMatching = true;
    public int fuzzyThreshold = 95;

    public String enemyHex = "#FF5555";
    public String allyHex = "#00AAAA";
    public String nationHex = "#0066FF";
    public String townHex = "#55FF55";
    public String neutralHex = "#FFAA00";

    public static void load() {
        if (Files.exists(PATH)) {
            try {
                INSTANCE = GSON.fromJson(Files.readString(PATH), BasttyHitboxesConfig.class);
                if (INSTANCE == null) INSTANCE = new BasttyHitboxesConfig();
            } catch (Exception ignored) {
                INSTANCE = new BasttyHitboxesConfig();
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(INSTANCE));
        } catch (IOException ignored) {
        }
    }

    public static float safeThickness() {
        float value = INSTANCE.hitboxThickness;
        if (Float.isNaN(value) || Float.isInfinite(value)) return 1.0f;
        return Math.max(0.25f, Math.min(10.0f, value));
    }
}
