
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

        // Villager status.
        VillagerStatus villagerStatus = getVillagerStatus(dayTime);

        // Build HUD lines, preserving individual text colours.
        List<HudLine> lines = new ArrayList<>();

        if (cfg.separateLines) {

            if (cfg.showIrl) {
                lines.add(new HudLine(
                        List.of(
                                new TextPart(
                                        "IRL: " + irl,
                                        TEXT_COLOR
                                )
                        )
                ));
            }

            if (cfg.showMc) {
                lines.add(new HudLine(
                        List.of(
                                new TextPart(
                                        "MC: " + mcTime,
                                        TEXT_COLOR
                                )
                        )
                ));
            }

            if (cfg.showVillagerStatus) {
                lines.add(new HudLine(
                        List.of(
                                new TextPart(
                                        "Villagers: " + villagerStatus.text,
                                        villagerStatus.color
                                )
                        )
                ));
            }

        } else {

            List<TextPart> combined = new ArrayList<>();

            if (cfg.showIrl) {
                combined.add(new TextPart(
                        "IRL: " + irl,
                        TEXT_COLOR
                ));
            }

            if (cfg.showMc) {
                if (!combined.isEmpty()) {
                    combined.add(new TextPart(" | ", TEXT_COLOR));
                }

                combined.add(new TextPart(
                        "MC: " + mcTime,
                        TEXT_COLOR
                ));
            }

            if (cfg.showVillagerStatus) {
                if (!combined.isEmpty()) {
                    combined.add(new TextPart(" | ", TEXT_COLOR));
                }

                combined.add(new TextPart(
                        "Villagers: " + villagerStatus.text,
                        villagerStatus.color
                ));
            }

            if (!combined.isEmpty()) {
                lines.add(new HudLine(combined));
            }
        }

        // Calculate HUD dimensions.
        int textWidth = 0;

        for (HudLine line : lines) {

            int lineWidth = 0;

            for (TextPart part : line.parts) {
                lineWidth += mc.textRenderer.getWidth(part.text);
            }

            textWidth = Math.max(textWidth, lineWidth);
        }

        int textHeight = lines.size() * LINE_HEIGHT;

        // Screen dimensions in GUI-scaled coordinates.
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int x = cfg.x;
        int y = cfg.y;

        // Calculate position using selected alignment.
        String alignment = cfg.alignment == null
                ? "TOP_LEFT"
                : cfg.alignment;

        switch (alignment) {

            case "TOP_RIGHT" -> {
                x = screenWidth - textWidth - cfg.x;
                y = cfg.y;
            }

            case "BOTTOM_LEFT" -> {
                x = cfg.x;
                y = screenHeight - textHeight - cfg.y;
            }

            case "BOTTOM_RIGHT" -> {
                x = screenWidth - textWidth - cfg.x;
                y = screenHeight - textHeight - cfg.y;
            }

            case "CENTER" -> {
                x = (screenWidth - textWidth) / 2 + cfg.x;
                y = (screenHeight - textHeight) / 2 + cfg.y;
            }

            default -> {
                x = cfg.x;
                y = cfg.y;
            }
        }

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

        // Render each line and preserve individual colours.
        for (int i = 0; i < lines.size(); i++) {

            int drawX = x;
            int drawY = y + (i * LINE_HEIGHT);

            for (TextPart part : lines.get(i).parts) {

                context.drawText(
                        mc.textRenderer,
                        Text.literal(part.text),
                        drawX,
                        drawY,
                        part.color,
                        true
                );

                drawX += mc.textRenderer.getWidth(part.text);
            }
        }

        matrices.popMatrix();
    }

    // Determine villager activity from Minecraft world time.
    private static VillagerStatus getVillagerStatus(long dayTime) {

        long time = Math.floorMod(dayTime, 24000L);

        if (time < 2000) {
            return new VillagerStatus("Waking up", YELLOW);
        }

        if (time < 9000) {
            return new VillagerStatus("Working / Trading", GREEN);
        }

        if (time < 11000) {
            return new VillagerStatus("Meeting / Socialising", YELLOW);
        }

        if (time < 12000) {
            return new VillagerStatus("Going to sleep", YELLOW);
        }

        return new VillagerStatus("Asleep", RED);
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

    private static class HudLine {

        private final List<TextPart> parts;

        private HudLine(List<TextPart> parts) {
            this.parts = parts;
        }
    }

    private static class TextPart {

        private final String text;
        private final int color;

        private TextPart(String text, int color) {
            this.text = text;
            this.color = color;
        }
    }

    private static class VillagerStatus {

        private final String text;
        private final int color;

        private VillagerStatus(String text, int color) {
            this.text = text;
            this.color = color;
        }
    }
}
