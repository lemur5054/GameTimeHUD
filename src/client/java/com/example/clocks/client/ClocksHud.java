package com.example.clocks.client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
public class ClocksHud {
    public static void render(DrawContext context, RenderTickCounter tick) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options.hudHidden || mc.world == null) return;
        ClocksConfig cfg = ClocksConfig.INSTANCE;
        if (!cfg.showIrl && !cfg.showMc) return;
        String irl = LocalTime.now().format(DateTimeFormatter.ofPattern(cfg.format24h ? "HH:mm" : "hh:mm a"));
        String mcTime = formatMc(mc.world.getTimeOfDay(), cfg.format24h);
        String line1 = cfg.showIrl ? "IRL: " + irl : null;
        String line2 = cfg.showMc ? "MC: " + mcTime : null;
        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.scale((float) cfg.scale, (float) cfg.scale);
        var tr = mc.textRenderer;
        int x = cfg.x, y = cfg.y;
        if (cfg.separateLines) {
            if (line1 != null) context.drawText(tr, Text.literal(line1), x, y, 0xFFFFFF, true);
            if (line2 != null) context.drawText(tr, Text.literal(line2), x, y + (line1 != null ? 10 : 0), 0xFFFFFF, true);
        } else {
            String joined = line1 == null ? line2 : (line2 == null ? line1 : line1 + " | " + line2);
            context.drawText(tr, Text.literal(joined), x, y, 0xFFFFFF, true);
        }
        matrices.popMatrix();
    }
    private static String formatMc(long dayTime, boolean h24) {
        long t = Math.floorMod(dayTime, 24000L);
        int hour = (int) ((t / 1000L + 6L) % 24L);
        int minute = (int) (t % 1000L * 60L / 1000L);
        if (h24) return String.format("%02d:%02d", hour, minute);
        String ampm = hour < 12 ? "AM" : "PM";
        int h12 = hour % 12; if (h12 == 0) h12 = 12;
        return String.format("%d:%02d %s", h12, minute, ampm);
    }
}
