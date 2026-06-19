package net.bastty.hitboxes;

import net.bastty.hitboxes.config.BasttyHitboxesConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.text.Text;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class BasttyHitboxesClient implements ClientModInitializer {
    private static final Map<UUID, Relation> CACHE = new HashMap<>();

    private static final int GREEN = 0x55FF55;
    private static final int DARK_GREEN = 0x00AA00;
    private static final int GOLD = 0xFFAA00;
    private static final int YELLOW = 0xFFFF55;
    private static final int DARK_AQUA = 0x00AAAA;
    private static final int AQUA = 0x55FFFF;
    private static final int RED = 0xFF5555;
    private static final int DARK_RED = 0xAA0000;

    @Override
    public void onInitializeClient() {
        BasttyHitboxesConfig.load();
        registerAlwaysOnRenderer();
        System.out.println("Bastty Hitboxes loaded");
    }

    private static void registerAlwaysOnRenderer() {
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            BasttyHitboxesConfig cfg = BasttyHitboxesConfig.INSTANCE;
            if (!cfg.enabled || !cfg.alwaysShowHitboxes) return;

            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) return;

            for (Entity entity : client.world.getEntities()) {
                if (cfg.playersOnly && !(entity instanceof AbstractClientPlayerEntity)) continue;
                if (!(entity instanceof AbstractClientPlayerEntity player)) continue;
                if (player == client.player && client.options.getPerspective().isFirstPerson()) continue;
                if (player.isInvisible()) continue;

                ColorRgb color = colourForPlayer(player);
                if (color == null) continue;

                Vec3d base = player.getEntityPos();
                Vec3d lerped = player.getLerpedPos(1.0f);
                Vec3d offset = lerped.subtract(base);
                Box box = player.getBoundingBox().offset(offset);

                GizmoDrawing.box(box, DrawStyle.stroked(color.toArgb(), BasttyHitboxesConfig.safeThickness()));
            }
        });
    }

    public static ColorRgb colourForPlayer(AbstractClientPlayerEntity player) {
        BasttyHitboxesConfig cfg = BasttyHitboxesConfig.INSTANCE;
        if (!cfg.enabled) return null;

        Relation relation = relationFor(player);
        if (relation == Relation.UNKNOWN) return null;

        return switch (relation) {
            case TOWN -> ColorRgb.fromHex(cfg.townHex);
            case NATION -> ColorRgb.fromHex(cfg.nationHex);
            case ALLY -> ColorRgb.fromHex(cfg.allyHex);
            case ENEMY -> ColorRgb.fromHex(cfg.enemyHex);
            case NEUTRAL -> ColorRgb.fromHex(cfg.neutralHex);
            default -> null;
        };
    }

    private static Relation relationFor(AbstractClientPlayerEntity player) {
        Relation live = readLiveRelation(player);
        if (live != Relation.UNKNOWN) {
            CACHE.put(player.getUuid(), live);
            return live;
        }
        if (BasttyHitboxesConfig.INSTANCE.cacheFallback) {
            return CACHE.getOrDefault(player.getUuid(), Relation.UNKNOWN);
        }
        return Relation.UNKNOWN;
    }

    private static Relation readLiveRelation(AbstractClientPlayerEntity player) {
        AbstractTeam team = player.getScoreboardTeam();
        if (team == null) return Relation.UNKNOWN;

        Integer color = null;
        Formatting formatting = team.getColor();
        if (formatting != null && formatting.getColorValue() != null) {
            color = formatting.getColorValue();
        }

        Text decorated = team.decorateName(Text.literal(""));
        if (color == null) color = firstTextColor(decorated);
        if (color == null) color = legacySectionColor(decorated.getString());
        if (color == null) return Relation.UNKNOWN;

        return relationFromColor(color);
    }

    private static Integer firstTextColor(Text text) {
        if (text == null) return null;
        AtomicReference<Integer> found = new AtomicReference<>();
        text.visit((style, string) -> {
            TextColor c = style.getColor();
            if (c != null && found.get() == null) found.set(c.getRgb());
            return Optional.empty();
        }, text.getStyle());
        return found.get();
    }

    private static Integer legacySectionColor(String s) {
        if (s == null) return null;
        for (int i = 0; i < s.length() - 1; i++) {
            char ch = s.charAt(i);
            if (ch == '§' || ch == '&') {
                return switch (Character.toLowerCase(s.charAt(i + 1))) {
                    case 'a' -> GREEN;
                    case '2' -> DARK_GREEN;
                    case '6' -> GOLD;
                    case 'e' -> YELLOW;
                    case '3' -> DARK_AQUA;
                    case 'b' -> AQUA;
                    case 'c' -> RED;
                    case '4' -> DARK_RED;
                    default -> null;
                };
            }
        }
        return null;
    }

    private static Relation relationFromColor(int rgb) {
        rgb &= 0xFFFFFF;

        if (rgb == GREEN) return Relation.TOWN;
        if (rgb == DARK_GREEN) return Relation.NATION;
        if (rgb == GOLD || rgb == YELLOW) return Relation.NEUTRAL;
        if (rgb == DARK_AQUA || rgb == AQUA) return Relation.ALLY;
        if (rgb == RED || rgb == DARK_RED) return Relation.ENEMY;

        if (!BasttyHitboxesConfig.INSTANCE.fuzzyMatching) return Relation.UNKNOWN;

        Relation closest = Relation.UNKNOWN;
        int best = Integer.MAX_VALUE;
        int[][] refs = {
                {GREEN, Relation.TOWN.ordinal()},
                {DARK_GREEN, Relation.NATION.ordinal()},
                {GOLD, Relation.NEUTRAL.ordinal()},
                {YELLOW, Relation.NEUTRAL.ordinal()},
                {DARK_AQUA, Relation.ALLY.ordinal()},
                {AQUA, Relation.ALLY.ordinal()},
                {RED, Relation.ENEMY.ordinal()},
                {DARK_RED, Relation.ENEMY.ordinal()}
        };

        for (int[] ref : refs) {
            int d = dist2(rgb, ref[0]);
            if (d < best) {
                best = d;
                closest = Relation.values()[ref[1]];
            }
        }

        int threshold = BasttyHitboxesConfig.INSTANCE.fuzzyThreshold;
        return best <= threshold * threshold * 3 ? closest : Relation.UNKNOWN;
    }

    private static int dist2(int a, int b) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int dr = ar - br, dg = ag - bg, db = ab - bb;
        return dr * dr + dg * dg + db * db;
    }
}
