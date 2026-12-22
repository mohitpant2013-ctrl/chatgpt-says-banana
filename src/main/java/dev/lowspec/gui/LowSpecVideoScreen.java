package dev.lowspec.gui;

import dev.lowspec.LowSpec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.options.VideoOptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class LowSpecVideoScreen extends Screen {
    /** Set to true once to let the vanilla video screen open (used by the "Vanilla Screen" button). */
    public static boolean bypass = false;

    private final Screen parent;
    private final GameOptions o;
    private int page = 0;
    private boolean terrainDirty = false;

    public LowSpecVideoScreen(Screen parent) {
        super(new LiteralText("Video Settings"));
        this.parent = parent;
        this.o = MinecraftClient.getInstance().options;
    }

    private static class Entry {
        final Supplier<String> text;
        final Runnable click;
        Entry(Supplier<String> text, Runnable click) { this.text = text; this.click = click; }
    }

    // ---------- helpers ----------
    private static <E extends Enum<E>> E nextEnum(E cur) {
        E[] v = cur.getDeclaringClass().getEnumConstants();
        return v[(cur.ordinal() + 1) % v.length];
    }
    private static String pretty(Enum<?> e) {
        String s = e.name().toLowerCase().replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
    private static int nextI(int cur, int... opts) {
        for (int v : opts) if (v > cur) return v;
        return opts[0];
    }
    private static double nextD(double cur, double... opts) {
        for (double v : opts) if (v > cur + 1e-6) return v;
        return opts[0];
    }
    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }
    private static String blocks(double d) { return (int) d + " blocks"; }

    // ---------- pages ----------
    private List<Entry> vanillaPage() {
        List<Entry> l = new ArrayList<>();
        l.add(new Entry(() -> "Graphics: " + pretty(o.graphicsMode), () -> {
            o.graphicsMode = nextEnum(o.graphicsMode);
            if (o.graphicsMode.name().equals("FABULOUS")) o.graphicsMode = nextEnum(o.graphicsMode);
            terrainDirty = true;
        }));
        l.add(new Entry(() -> "Render Distance: " + o.viewDistance + " chunks", () -> {
            o.viewDistance = nextI(o.viewDistance, 4, 6, 8, 10, 12, 16, 2);
        }));
        l.add(new Entry(() -> "Max Framerate: " + (o.maxFps >= 260 ? "Unlimited" : o.maxFps + " FPS"), () -> {
            o.maxFps = nextI(o.maxFps, 30, 60, 90, 120, 144, 260, 10);
            MinecraftClient.getInstance().getWindow().setFramerateLimit(o.maxFps);
        }));
        l.add(new Entry(() -> "VSync: " + onOff(o.enableVsync), () -> {
            o.enableVsync = !o.enableVsync;
            MinecraftClient.getInstance().getWindow().setVsync(o.enableVsync);
        }));
        l.add(new Entry(() -> "Smooth Lighting: " + pretty(o.ao), () -> {
            o.ao = nextEnum(o.ao);
            terrainDirty = true;
        }));
        l.add(new Entry(() -> "Biome Blend: " + (o.biomeBlendRadius * 2 + 1) + "x" + (o.biomeBlendRadius * 2 + 1), () -> {
            o.biomeBlendRadius = nextI(o.biomeBlendRadius, 1, 2, 3, 5, 7, 0);
            terrainDirty = true;
        }));
        l.add(new Entry(() -> "View Bobbing: " + onOff(o.bobView), () -> o.bobView = !o.bobView));
        l.add(new Entry(() -> "Clouds: " + pretty(o.cloudRenderMode), () -> o.cloudRenderMode = nextEnum(o.cloudRenderMode)));
        l.add(new Entry(() -> "Particles: " + pretty(o.particles), () -> o.particles = nextEnum(o.particles)));
        l.add(new Entry(() -> "Entity Distance: " + Math.round(o.entityDistanceScaling * 100) + "%", () -> {
            o.entityDistanceScaling = (float) nextD(o.entityDistanceScaling, 0.5, 0.75, 1.0, 1.5, 2.0);
        }));
        l.add(new Entry(() -> "Entity Shadows: " + onOff(o.entityShadows), () -> o.entityShadows = !o.entityShadows));
        l.add(new Entry(() -> "FOV: " + (int) o.fov, () -> o.fov = nextD(o.fov, 60, 70, 80, 90, 100, 110, 30)));
        l.add(new Entry(() -> "Brightness: " + (o.gamma < 0.25 ? "Moody" : o.gamma < 0.75 ? "Default" : "Bright"),
                () -> o.gamma = nextD(o.gamma, 0.5, 1.0, 0.0)));
        l.add(new Entry(() -> "GUI Scale: " + (o.guiScale == 0 ? "Auto" : o.guiScale + "x"), () -> {
            o.guiScale = nextI(o.guiScale, 1, 2, 3, 4, 0);
            MinecraftClient.getInstance().onResolutionChanged();
        }));
        l.add(new Entry(() -> "Attack Indicator: " + pretty(o.attackIndicator), () -> o.attackIndicator = nextEnum(o.attackIndicator)));
        l.add(new Entry(() -> "Vanilla Screen...", () -> {
            bypass = true;
            MinecraftClient.getInstance().openScreen(new VideoOptionsScreen(parent, o));
        }));
        return l;
    }

    private List<Entry> lowSpecPage() {
        List<Entry> l = new ArrayList<>();
        l.add(new Entry(() -> "Bamboo/Jungle Preset", () -> { LowSpec.applyBambooPreset(); }));
        l.add(new Entry(() -> "Chunk Work Time: " + (int) (LowSpec.CHUNK_UPDATE_TIME_SCALE * 100) + "%",
                () -> LowSpec.CHUNK_UPDATE_TIME_SCALE = nextD(LowSpec.CHUNK_UPDATE_TIME_SCALE, 0.3, 0.4, 0.5, 0.75, 1.0)));
        l.add(new Entry(() -> "Particle Distance: " + blocks(LowSpec.PARTICLE_DIST),
                () -> LowSpec.PARTICLE_DIST = nextD(LowSpec.PARTICLE_DIST, 12, 16, 24, 32, 48)));
        l.add(new Entry(() -> "Particles Per Tick: " + LowSpec.PARTICLES_PER_TICK,
                () -> LowSpec.PARTICLES_PER_TICK = nextI(LowSpec.PARTICLES_PER_TICK, 60, 120, 200, 300, 600)));
        l.add(new Entry(() -> "Mob Distance: " + blocks(LowSpec.ENTITY_DIST),
                () -> LowSpec.ENTITY_DIST = nextD(LowSpec.ENTITY_DIST, 24, 32, 48, 64, 96)));
        l.add(new Entry(() -> "Block Entity Distance: " + blocks(LowSpec.BLOCK_ENTITY_DIST),
                () -> LowSpec.BLOCK_ENTITY_DIST = nextD(LowSpec.BLOCK_ENTITY_DIST, 16, 24, 32, 48, 64)));
        l.add(new Entry(() -> "Item/XP Distance: " + blocks(LowSpec.SMALL_ENTITY_DIST),
                () -> LowSpec.SMALL_ENTITY_DIST = nextD(LowSpec.SMALL_ENTITY_DIST, 12, 16, 24, 32, 48)));
        l.add(new Entry(() -> "Name Tag Distance: " + blocks(LowSpec.NAMETAG_DIST),
                () -> LowSpec.NAMETAG_DIST = nextD(LowSpec.NAMETAG_DIST, 8, 12, 16, 24, 32)));
        l.add(new Entry(() -> "Sign Distance: " + blocks(LowSpec.SIGN_DIST),
                () -> LowSpec.SIGN_DIST = nextD(LowSpec.SIGN_DIST, 8, 12, 16, 24, 32)));
        l.add(new Entry(() -> "Animated Textures: every " + LowSpec.ANIMATED_TEXTURE_EVERY + " tick(s)",
                () -> LowSpec.ANIMATED_TEXTURE_EVERY = nextI(LowSpec.ANIMATED_TEXTURE_EVERY, 2, 4, 8, 1)));
        l.add(new Entry(() -> "Background FPS: " + LowSpec.UNFOCUSED_FPS,
                () -> LowSpec.UNFOCUSED_FPS = nextI(LowSpec.UNFOCUSED_FPS, 10, 30, 60, 5)));
        l.add(new Entry(() -> "Rain/Snow: " + (LowSpec.DISABLE_WEATHER ? "Hidden" : "Shown"),
                () -> LowSpec.DISABLE_WEATHER = !LowSpec.DISABLE_WEATHER));
        l.add(new Entry(() -> "Vignette: " + (LowSpec.DISABLE_VIGNETTE ? "Hidden" : "Shown"),
                () -> LowSpec.DISABLE_VIGNETTE = !LowSpec.DISABLE_VIGNETTE));
        l.add(new Entry(() -> "Fire Overlay: " + (LowSpec.DISABLE_FIRE_OVERLAY ? "Hidden" : "Shown"),
                () -> LowSpec.DISABLE_FIRE_OVERLAY = !LowSpec.DISABLE_FIRE_OVERLAY));
        return l;
    }

    // ---------- screen ----------
    @Override
    protected void init() {
        List<Entry> entries = page == 0 ? vanillaPage() : lowSpecPage();
        int leftX = this.width / 2 - 155;
        int rightX = this.width / 2 + 5;
        int top = 32;
        for (int idx = 0; idx < entries.size(); idx++) {
            final Entry e = entries.get(idx);
            int x = (idx % 2 == 0) ? leftX : rightX;
            int y = top + (idx / 2) * 22;
            this.addButton(new ButtonWidget(x, y, 150, 20, new LiteralText(e.text.get()), btn -> {
                e.click.run();
                if (e == entries.get(0) && page == 1) {
                    // preset changes many values: rebuild the page so every label updates
                    this.init(this.client, this.width, this.height);
                } else {
                    btn.setMessage(new LiteralText(e.text.get()));
                }
            }));
        }
        int bottom = this.height - 28;
        this.addButton(new ButtonWidget(this.width / 2 - 155, bottom, 100, 20,
                new LiteralText(page == 0 ? "LowSpec >" : "< Video"), btn -> {
            page = 1 - page;
            this.init(this.client, this.width, this.height);
        }));
        this.addButton(new ButtonWidget(this.width / 2 - 50, bottom, 205, 20, new LiteralText("Done"),
                btn -> this.client.openScreen(parent)));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.renderBackground(matrices);
        drawCenteredText(matrices, this.textRenderer, (Text) new LiteralText(page == 0 ? "Video Settings" : "LowSpec Settings"),
                this.width / 2, 12, 0xFFFFFF);
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public void onClose() {
        this.client.openScreen(parent);
    }

    @Override
    public void removed() {
        o.write();
        LowSpec.saveConfig();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (terrainDirty && mc.world != null) mc.worldRenderer.reload();
    }
}
