package dev.lowspec;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class LowSpec implements ClientModInitializer {
    // Distances (blocks)
    public static volatile double PARTICLE_DIST = 24.0;
    public static volatile double ENTITY_DIST = 48.0;
    public static volatile double BLOCK_ENTITY_DIST = 32.0;
    public static volatile double SMALL_ENTITY_DIST = 24.0;  // dropped items, xp orbs
    public static volatile double DECOR_ENTITY_DIST = 32.0;  // armor stands, item frames
    public static volatile double NAMETAG_DIST = 16.0;       // floating name tags
    public static volatile double SIGN_DIST = 16.0;          // signs
    // Budgets / rates
    public static volatile int PARTICLES_PER_TICK = 300;
    public static volatile int ANIMATED_TEXTURE_EVERY = 2;
    public static volatile int UNFOCUSED_FPS = 10;
    public static volatile double CHUNK_UPDATE_TIME_SCALE = 0.5;
    // Switches
    public static volatile boolean DISABLE_CLOUDS = false;
    public static volatile boolean DISABLE_WEATHER = false;
    public static volatile boolean DISABLE_VIGNETTE = true;
    public static volatile boolean DISABLE_ENTITY_SHADOWS = true;
    public static volatile boolean DISABLE_FIRE_OVERLAY = false;

    public static volatile int particlesThisTick = 0;
    public static volatile int textureTick = 0;
    private static boolean glLogged = false;

    @Override
    public void onInitializeClient() {
        loadConfig();
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            particlesThisTick = 0;
            if (!glLogged) {
                glLogged = true;
                try {
                    System.out.println("[LowSpec] GL renderer: " + GL11.glGetString(GL11.GL_RENDERER)
                            + " | GL version: " + GL11.glGetString(GL11.GL_VERSION));
                } catch (Throwable t) {
                    System.out.println("[LowSpec] could not read GL info: " + t);
                }
            }
        });
        System.out.println("[LowSpec] loaded");
    }

    /** One-click settings for heavy biomes like bamboo jungle. */
    public static void applyBambooPreset() {
        PARTICLE_DIST = 16.0;
        ENTITY_DIST = 32.0;
        BLOCK_ENTITY_DIST = 24.0;
        SMALL_ENTITY_DIST = 16.0;
        DECOR_ENTITY_DIST = 24.0;
        NAMETAG_DIST = 12.0;
        SIGN_DIST = 12.0;
        PARTICLES_PER_TICK = 120;
        ANIMATED_TEXTURE_EVERY = 4;
        CHUNK_UPDATE_TIME_SCALE = 0.4;
        DISABLE_WEATHER = true;
        DISABLE_VIGNETTE = true;
        DISABLE_ENTITY_SHADOWS = true;
        saveConfig();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("lowspec.properties");
    }

    public static void loadConfig() {
        Properties p = new Properties();
        if (Files.exists(file())) {
            try (InputStream in = Files.newInputStream(file())) {
                p.load(in);
            } catch (IOException e) {
                System.out.println("[LowSpec] config read failed, using defaults: " + e);
            }
        }
        PARTICLE_DIST = d(p, "particle_distance", PARTICLE_DIST);
        ENTITY_DIST = d(p, "entity_distance", ENTITY_DIST);
        BLOCK_ENTITY_DIST = d(p, "block_entity_distance", BLOCK_ENTITY_DIST);
        SMALL_ENTITY_DIST = d(p, "item_and_xp_distance", SMALL_ENTITY_DIST);
        DECOR_ENTITY_DIST = d(p, "armorstand_and_frame_distance", DECOR_ENTITY_DIST);
        NAMETAG_DIST = d(p, "nametag_distance", NAMETAG_DIST);
        SIGN_DIST = d(p, "sign_distance", SIGN_DIST);
        PARTICLES_PER_TICK = i(p, "particles_per_tick", PARTICLES_PER_TICK, 10);
        ANIMATED_TEXTURE_EVERY = i(p, "animated_texture_every_n_ticks", ANIMATED_TEXTURE_EVERY, 1);
        UNFOCUSED_FPS = i(p, "unfocused_fps", UNFOCUSED_FPS, 1);
        CHUNK_UPDATE_TIME_SCALE = Math.max(0.1, Math.min(1.0, raw(p, "chunk_update_time_scale", CHUNK_UPDATE_TIME_SCALE)));
        DISABLE_CLOUDS = b(p, "disable_clouds", DISABLE_CLOUDS);
        DISABLE_WEATHER = b(p, "disable_weather", DISABLE_WEATHER);
        DISABLE_VIGNETTE = b(p, "disable_vignette", DISABLE_VIGNETTE);
        DISABLE_ENTITY_SHADOWS = b(p, "disable_entity_shadows", DISABLE_ENTITY_SHADOWS);
        DISABLE_FIRE_OVERLAY = b(p, "disable_fire_overlay", DISABLE_FIRE_OVERLAY);
        saveConfig();
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("particle_distance", String.valueOf(PARTICLE_DIST));
        p.setProperty("entity_distance", String.valueOf(ENTITY_DIST));
        p.setProperty("block_entity_distance", String.valueOf(BLOCK_ENTITY_DIST));
        p.setProperty("item_and_xp_distance", String.valueOf(SMALL_ENTITY_DIST));
        p.setProperty("armorstand_and_frame_distance", String.valueOf(DECOR_ENTITY_DIST));
        p.setProperty("nametag_distance", String.valueOf(NAMETAG_DIST));
        p.setProperty("sign_distance", String.valueOf(SIGN_DIST));
        p.setProperty("particles_per_tick", String.valueOf(PARTICLES_PER_TICK));
        p.setProperty("animated_texture_every_n_ticks", String.valueOf(ANIMATED_TEXTURE_EVERY));
        p.setProperty("unfocused_fps", String.valueOf(UNFOCUSED_FPS));
        p.setProperty("chunk_update_time_scale", String.valueOf(CHUNK_UPDATE_TIME_SCALE));
        p.setProperty("disable_clouds", String.valueOf(DISABLE_CLOUDS));
        p.setProperty("disable_weather", String.valueOf(DISABLE_WEATHER));
        p.setProperty("disable_vignette", String.valueOf(DISABLE_VIGNETTE));
        p.setProperty("disable_entity_shadows", String.valueOf(DISABLE_ENTITY_SHADOWS));
        p.setProperty("disable_fire_overlay", String.valueOf(DISABLE_FIRE_OVERLAY));
        try (OutputStream out = Files.newOutputStream(file())) {
            p.store(out, "LowSpec. Distances in blocks (min 4). Lower = more FPS. Changes from the video screen apply immediately.");
        } catch (IOException e) {
            System.out.println("[LowSpec] config write failed: " + e);
        }
    }

    private static double raw(Properties p, String k, double def) {
        try { return Double.parseDouble(p.getProperty(k, "").trim()); } catch (Exception e) { return def; }
    }
    private static double d(Properties p, String k, double def) {
        double v = raw(p, k, def);
        return v < 4.0 ? 4.0 : v;
    }
    private static int i(Properties p, String k, int def, int min) {
        try { int v = Integer.parseInt(p.getProperty(k, "").trim()); return v < min ? min : v; }
        catch (Exception e) { return def; }
    }
    private static boolean b(Properties p, String k, boolean def) {
        String v = p.getProperty(k);
        return v == null ? def : Boolean.parseBoolean(v.trim());
    }
}
