package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.client.input.ArmorInput;
import com.atlanticpho.destiny2mod.client.patrol.PatrolClient;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.ghost.GhostInteraction;
import com.atlanticpho.destiny2mod.patrol.PatrolService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** World-space navigation remains playable. Only the interface is animated here. */
public final class GhostOverlay {
    private static final int WHITE = 0xffeef2f3, MUTED = 0xffb9c7cd, CYAN = 0xffa3e2ed, AMBER = 0xffefd295;
    private static final ResourceLocation FACE = ResourceLocation.fromNamespaceAndPath("destiny2mod", "inspect");
    private static final ResourceLocation TITLE = ResourceLocation.fromNamespaceAndPath("destiny2mod", "inspect_title");

    private static Component label(String key) {
        return Component.translatable("ghost.destiny2mod." + key).withStyle(Style.EMPTY.withFont(FACE));
    }
    private static Component label(String key, Object... args) {
        return Component.translatable("ghost.destiny2mod." + key, args).withStyle(Style.EMPTY.withFont(FACE));
    }
    private static int alpha(int color, float opacity) {
        return (color & 0xffffff) | (Math.round((color >>> 24) * opacity) << 24);
    }
    public static float opacity(GhostEntity ghost, float partial) {
        float age = ghost.level().getGameTime() - ghost.transitionStarted() + partial;
        float t = ghost.phase() == GhostEntity.RECALLING ? 1 - age / 8f : age / 8f;
        t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t);
    }
    public static boolean visible() {
        var mc = Minecraft.getInstance(); var ghost = GhostClient.ownGhost();
        return mc.screen == null && !mc.options.hideGui && mc.player != null && mc.player.isAlive()
            && !mc.player.isSpectator() && ghost != null && opacity(ghost, 0) > 0;
    }
    public static void render(GuiGraphics g, GhostEntity ghost, float partial) {
        float fade = opacity(ghost, partial); if (fade < 4f / 255) return;
        var mc = Minecraft.getInstance();
        // A single logical canvas keeps the central world view clear at every GUI scale.
        float scale = Math.min(g.guiWidth() / 640f, g.guiHeight() / 360f);
        int width = Math.round(g.guiWidth() / scale), height = Math.round(g.guiHeight() / scale);
        int margin = 26, panel = 204, right = width - margin - panel;
        g.pose().pushPose(); g.pose().scale(scale, scale, 1);
        try {
            g.fillGradient(0, 0, width, 92, alpha(0xa8101a24, fade), 0x00101a24);
            g.fillGradient(0, height - 66, width, height, 0x00101a24, alpha(0xd0101821, fade));
            // Horizontal edge shade; the world at the center retains its original brightness.
            int edge=alpha(0x74121e28,fade);
            g.pose().pushPose();
            try{
                g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90));
                g.fillGradient(0,-256,height,0,0x00121e28,edge);
                g.fillGradient(0,-width,height,256-width,edge,0x00121e28);
            }finally{g.pose().popPose();}
            int slide = Math.round((1 - fade) * 12);
            g.pose().pushPose(); try { g.pose().translate(-slide, 0, 0);
            diamond(g, margin + 7, 32, 7, alpha(CYAN, fade));
            text(g, label("navigation").copy().withStyle(Style.EMPTY.withFont(TITLE)), margin + 25, 25, WHITE, fade);
            text(g, label("identity", mc.player.getDisplayName(), com.atlanticpho.destiny2mod.client.ClientLightData.currentLight,
                com.atlanticpho.destiny2mod.client.ClientLightData.lightCap), margin + 25, 41, MUTED, fade);
            g.fill(margin, 59, margin + panel, 60, alpha(0x60d6e4e7, fade));
            objective(g, margin, 79, panel, fade);
            var sparrowReason = com.atlanticpho.destiny2mod.client.mobility.MobilityClient.summonReason();
            text(g, Component.literal("[").append(GhostClient.INTERACT.getTranslatedKeyMessage()).append("] ").append(sparrowReason.isEmpty()?"召唤快雀":sparrowReason), margin, height-79, sparrowReason.isEmpty()?CYAN:MUTED, fade);
            } finally {g.pose().popPose();}

            var taskState = PatrolClient.state;
            if (taskState.getBoolean("Active") && taskState.getBoolean("InDimension")) {
                var target = Vec3.atCenterOf(BlockPos.of(taskState.getLong("Target")));
                var delta = target.subtract(mc.player.getEyePosition());
                double angle = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-delta.x, delta.z)) - mc.player.getYRot());
                int markerX = width / 2 + (int) Math.clamp(angle, -width / 2d + 246, width / 2d - 246);
                diamond(g, markerX, 68, 4, alpha(CYAN, fade));
                var distance = Component.literal((int) Math.ceil(mc.player.position().distanceTo(target)) + " m").withStyle(Style.EMPTY.withFont(FACE));
                text(g, distance, markerX - mc.font.width(distance) / 2, 79, MUTED, fade);
            }

            g.pose().pushPose(); try { g.pose().translate(slide, 0, 0);
            String state = switch (ghost.phase()) {
                case GhostEntity.SCANNING -> "scanning"; case GhostEntity.PAUSED -> "paused";
                case GhostEntity.RECALLING -> "recalling"; default -> "ready";
            };
            int accent = ghost.phase() == GhostEntity.PAUSED ? AMBER : CYAN;
            text(g, label("link"), right, 26, MUTED, fade);
            g.fill(right, 44, right + panel, 45, alpha(0x60d6e4e7, fade));
            diamond(g, right + 4, 63, 4, alpha(accent, fade));
            int y = wrap(g, label(state), right + 18, 58, panel - 18, accent, fade) + 14;
            boolean scanning = ghost.phase() == GhostEntity.SCANNING || ghost.phase() == GhostEntity.PAUSED;
            if (scanning) {
                int total = PatrolService.SCAN_DURATION_TICKS, ticks = Mth.clamp(ghost.scanTicks(), 0, total);
                text(g, label("scan_progress", ticks * 100 / total, (total - ticks + 19) / 20), right, y, WHITE, fade);
                y += 18;
                g.fill(right, y, right + panel, y + 3, alpha(0x60647782, fade));
                g.fill(right, y, right + panel * ticks / total, y + 3, alpha(accent, fade));
                y += 16;
                if (ghost.phase() == GhostEntity.PAUSED && ghost.target().isPresent()) {
                    int distance = (int) Math.ceil(mc.player.position().distanceTo(Vec3.atCenterOf(ghost.target().get())));
                    wrap(g, label("scan_return", distance, (int) PatrolService.SCAN_RADIUS), right, y, panel, MUTED, fade);
                } else wrap(g, label("scan_hold", (int) PatrolService.SCAN_RADIUS), right, y, panel, MUTED, fade);
            } else if (ghost.phase() != GhostEntity.RECALLING) {
                wrap(g, label("navigation_hint", GhostClient.INTERACT.getTranslatedKeyMessage()), right, y, panel, MUTED, fade);
            }
            } finally {g.pose().popPose();}

            int cell = (width - 2 * margin) / 3;
            var exit=mc.font.split(label("exit_key", GhostClient.SUMMON.getTranslatedKeyMessage()),cell-12);
            var character=mc.font.split(label("character_key", ArmorInput.KEY.getTranslatedKeyMessage()),cell-12);
            var combat=mc.font.split(label("combat_key", mc.options.keyAttack.getTranslatedKeyMessage(), mc.options.keyUse.getTranslatedKeyMessage()),cell-12);
            int rows=Math.max(1,Math.max(exit.size(),Math.max(character.size(),combat.size())));
            int bottom = height - 15 - rows * 12;
            g.fill(margin, bottom - 13, width - margin, bottom - 12, alpha(0x60d6e4e7, fade));
            // Each cell wraps independently, including custom/localized key names.
            for(int i=0;i<3;i++){
                var lines=i==0?exit:i==1?character:combat;
                int y=bottom;
                for(var line:lines){g.drawString(mc.font,line,margin+cell*i,y,alpha(i==2?MUTED:WHITE,fade),false);y+=12;}
            }
        } finally { g.pose().popPose(); }
    }

    private static void objective(GuiGraphics g, int x, int y, int width, float fade) {
        var mc = Minecraft.getInstance(); var state = PatrolClient.state;
        var task = GhostInteraction.Context.client(state);
        text(g, label("tracked"), x, y, MUTED, fade); y += 22;
        if (task == null) { wrap(g, label("no_objective"), x, y, width, WHITE, fade); return; }
        int accent = task.complete() ? 0xffa6e6bb : CYAN;
        String objective = task.complete() ? "reward_ready" : task.kind() == 4 ? "survey_objective" : task.kind() == 5 ? "collect_objective" : task.kind() == 1 ? "recon_objective" : "combat_objective";
        y = wrap(g, label(objective), x, y, width, WHITE, fade) + 10;
        String detail = !state.getBoolean("InDimension") ? "return_dimension"
            : task.complete() ? "reward_hint" : task.kind() == 4 ? "next_survey" : task.kind() == 5 ? (task.progress()==2 ? "return_samples" : "next_sample") : task.kind() == 1 ? "next_scan" : "kill_progress";
        y = wrap(g, label(detail, task.kind() != 0 ? Math.min(task.progress() + 1, 2) : task.progress()), x, y, width, MUTED, fade) + 13;
        double progress = task.complete() ? 1 : task.kind() != 0 ? task.progress() / 2d : task.progress() / 12d;
        g.fill(x, y, x + width, y + 2, alpha(0x60647782, fade));
        g.fill(x, y, x + (int) (width * Math.clamp(progress, 0, 1)), y + 2, alpha(accent, fade)); y += 15;
        if (state.getBoolean("InDimension")) {
            int distance = (int) Math.ceil(mc.player.position().distanceTo(Vec3.atCenterOf(BlockPos.of(state.getLong("Target")))));
            int seconds = Math.max(0, state.getInt("Seconds"));
            wrap(g, task.complete() ? label("target_distance", distance)
                : label("target_time", distance, String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60)), x, y, width, MUTED, fade);
        }
    }
    private static void text(GuiGraphics g, Component value, int x, int y, int color, float fade) {
        g.drawString(Minecraft.getInstance().font, value, x, y, alpha(color, fade), false);
    }
    private static int wrap(GuiGraphics g, Component value, int x, int y, int width, int color, float fade) {
        var font = Minecraft.getInstance().font;
        for (var line : font.split(value, width)) { g.drawString(font, line, x, y, alpha(color, fade), false); y += 12; }
        return y;
    }
    private static void diamond(GuiGraphics g, int x, int y, int radius, int color) {
        for (int i = -radius; i <= radius; i++) {
            int j = radius - Math.abs(i);
            g.fill(x + i, y - j, x + i + 1, y - j + 1, color);
            g.fill(x + i, y + j, x + i + 1, y + j + 1, color);
        }
    }
    private GhostOverlay() {}
}
