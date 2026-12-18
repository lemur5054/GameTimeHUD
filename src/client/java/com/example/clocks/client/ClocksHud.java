
package com.example.clocks.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ClocksHud {

    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int BACKGROUND_COLOR = 0xB0000000;

    private static final int GREEN = 0xFF55FF55;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFFF55;

    private static final int PADDING = 4;
    private static final int LINE_HEIGHT = 11;

    public static void render(DrawContext context, RenderTickCounter tick) {

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.player == null || mc.world == null || mc.options.hudHidden) {
            return;
        }

        ClocksConfig cfg = ClocksConfig.INSTANCE;

        if (cfg == null || !cfg.enabled) {
            return;
        }

        if (!cfg.showIrl && !cfg.showMc && !cfg.showVillagerStatus) {
            return;
        }

        // Validate scale.
        double configuredScale = cfg.scale;

        if (!Double.isFinite(configuredScale)) {
            configuredScale = 1.0;
        }

        float scale = (float) Math.max(
                0.5,
                Math.min(configuredScale, 4.0)
        );

        // Real-world time.
        String irl = LocalTime.now().format(
                DateTimeFormatter.ofPattern(
                        cfg.format24h ? "HH:mm" : "hh:mm a"
                )
        );

        // Minecraft time.
        long dayTime = mc.world.getTimeOfDay();

        String mcTime = formatMc(dayTime, cfg.format24h);

        String line1 = cfg.showIrl ? "IRL: " + irl : null;
        String line2 = cfg.showMc ? "MC: " + mcTime : null;

        // Villager status.
        VillagerStatus villagerStatus = getVillagerStatus(dayTime);

        String line3 = cfg.showVillagerStatus
                ? "Villagers: " + villagerStatus.text
                : null;

        // Build the clock lines.
        List<String> whiteLines = new ArrayList<>();

        if (cfg.separateLines) {

            if (line1 != null) {
                whiteLines.add(line1);
            }

            if (line2 != null) {
                whiteLines.add(line2);
            }

        } else {

            String combined;

            if (line1 == null) {
                combined = line2;
            } else if (line2 == null) {
                combined = line1;
            } else {
                combined = line1 + " | " + line2;
            }

            if (combined != null) {
                whiteLines.add(combined);
            }
        }

        // Calculate background dimensions.
        var textRenderer = mc.textRenderer;

        int textWidth = 0;

        for (String line : whiteLines) {
            textWidth = Math.max(
                    textWidth,
                    textRenderer.getWidth(line)
            );
        }

        if (line3 != null) {
            textWidth = Math.max(
                    textWidth,
                    textRenderer.getWidth(line3)
            );
        }

        int totalLines = whiteLines.size() + (line3 != null ? 1 : 0);

        int textHeight = totalLines * LINE_HEIGHT;

        int x = cfg.x;
        int y = cfg.y;

        var matrices = context.getMatrices();

        matrices.pushMatrix();
        matrices.scale(scale, scale);

        // Background.
        if (!cfg.transparentBackground) {

            context.fill(
                    x - PADDING,
                    y - PADDING,
                    x + textWidth + PADDING,
                    y + textHeight + PADDING - 1,
                    BACKGROUND_COLOR
            );
        }

        // Draw clock lines in white.
        for (int i = 0; i < whiteLines.size(); i++) {

            context.drawText(
                    textRenderer,
                    Text.literal(whiteLines.get(i)),
                    x,
                    y + (i * LINE_HEIGHT),
                    TEXT_COLOR,
                    true
            );
        }

        // Draw villager status in its activity colour.
        if (line3 != null) {

            context.drawText(
                    textRenderer,
                    Text.literal(line3),
                    x,
                    y + (whiteLines.size() * LINE_HEIGHT),
                    villagerStatus.color,
                    true
            );
        }

        matrices.popMatrix();
    }

    // Determine villager activity from Minecraft world time.
    private static VillagerStatus getVillagerStatus(long dayTime) {

        long time = Math.floorMod(dayTime, 24000L);

        // Before waking.
        if (time < 10) {
            return new VillagerStatus("Asleep", RED);
        }

        // 06:00 - 08:00
        if (time < 2000) {
            return new VillagerStatus("Waking up", YELLOW);
        }

        // 08:00 - 15:00
        if (time < 9000) {
            return new VillagerStatus("Working / Trading", GREEN);
        }

        // 15:00 - 17:00
        if (time < 11000) {
            return new VillagerStatus("Meeting / Socialising", YELLOW);
        }

        // 17:00 - 18:00
        if (time < 12000) {
            return new VillagerStatus("Going to sleep", YELLOW);
        }

        // 18:00 - 06:00
        return new VillagerStatus("Asleep", RED);
    }

    private static class VillagerStatus {

        private final String text;
        private final int color;

        private VillagerStatus(String text, int color) {
            this.text = text;
            this.color = color;
        }
    }

    // Format Minecraft time.
    private static String formatMc(long dayTime, boolean h24) {

        long time = Math.floorMod(dayTime, 24000L);

        int hour = (int) ((time / 1000L + 6L) % 24L);

        int minute = (int) (time % 1000L * 60L / 1000L);

        if (h24) {
            return String.format("%02d:%02d", hour, minute);
        }

        String ampm = hour < 12 ? "AM" : "PM";

        int hour12 = hour % 12;

        if (hour12 == 0) {
            hour12 = 12;
        }

        return String.format(
                "%d:%02d %s",
                hour12,
                minute,
                ampm
        );
    }
}
