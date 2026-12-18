package com.example.clocks.client;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;
public class ClocksConfigScreen extends Screen {
    private final Screen parent;
    public ClocksConfigScreen(Screen parent) { super(Text.literal("Clocks config")); this.parent = parent; }
    @Override
    protected void init() {
        ClocksConfig cfg = ClocksConfig.INSTANCE;
        int cx = this.width / 2;
        int y = 40;
        int gap = 26;
        int btnW = 140;
        addDrawableChild(ButtonWidget.builder(label("Show IRL", cfg.showIrl), b -> { cfg.showIrl = !cfg.showIrl; b.setMessage(label("Show IRL", cfg.showIrl)); ClocksConfig.save(); }).dimensions(cx - 160, y, btnW, 20).build()); y += gap;
        addDrawableChild(ButtonWidget.builder(label("Show MC", cfg.showMc), b -> { cfg.showMc = !cfg.showMc; b.setMessage(label("Show MC", cfg.showMc)); ClocksConfig.save(); }).dimensions(cx - 160, y, btnW, 20).build()); y += gap;
        addDrawableChild(ButtonWidget.builder(label("24h Format", cfg.format24h), b -> { cfg.format24h = !cfg.format24h; b.setMessage(label("24h Format", cfg.format24h)); ClocksConfig.save(); }).dimensions(cx - 160, y, btnW, 20).build()); y += gap;
        addDrawableChild(ButtonWidget.builder(label("Separate Lines", cfg.separateLines), b -> { cfg.separateLines = !cfg.separateLines; b.setMessage(label("Separate Lines", cfg.separateLines)); ClocksConfig.save(); }).dimensions(cx - 160, y, btnW, 20).build());
        y = 40;
        addDrawableChild(new ConfigSlider(cx + 20, y, btnW, 20, "Scale", 0.25, 4.0, cfg.scale, 2, v -> cfg.scale = v)); y += gap;
        addDrawableChild(new ConfigSlider(cx + 20, y, btnW, 20, "X", 0, this.width - 100, cfg.x, 0, v -> cfg.x = (int) v)); y += gap;
        addDrawableChild(new ConfigSlider(cx + 20, y, btnW, 20, "Y", 0, this.height - 40, cfg.y, 0, v -> cfg.y = (int) v));
        addDrawableChild(ButtonWidget.builder(Text.literal("Reset To Default"), b -> { ClocksConfig.reset(); if (this.client != null) this.client.setScreen(new ClocksConfigScreen(this.parent)); }).dimensions(cx - 160, this.height - 30, btnW, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> this.close()).dimensions(cx + 20, this.height - 30, btnW, 20).build());
    }
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawText(this.textRenderer, this.title, this.width / 2 - this.textRenderer.getWidth(this.title) / 2, 15, 0xFFFFFF, true);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override
    public void close() { if (this.client != null) this.client.setScreen(this.parent); }
    private static Text label(String name, boolean on) { return Text.literal(name + ": ").append(Text.literal(on ? "ON" : "OFF").styled(s -> s.withColor(on ? 0x55FF55 : 0xFF5555))); }
    static class ConfigSlider extends SliderWidget {
        private final String name; private final double min, max; private final int decimals; private final java.util.function.DoubleConsumer setter;
        ConfigSlider(int x, int y, int w, int h, String name, double min, double max, double current, int decimals, java.util.function.DoubleConsumer setter) {
            super(x, y, w, h, Text.literal(name), (current - min) / (max - min));
            this.name = name; this.min = min; this.max = max; this.decimals = decimals; this.setter = setter; updateMessage();
        }
        @Override protected void updateMessage() { double v = min + this.value * (max - min); setMessage(Text.literal(name + ": " + (decimals == 0 ? String.valueOf((int) v) : String.format("%." + decimals + "f", v)))); }
        @Override protected void applyValue() { double v = min + this.value * (max - min); setter.accept(v); ClocksConfig.save(); }
    }
}
