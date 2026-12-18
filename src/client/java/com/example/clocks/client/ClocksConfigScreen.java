
package com.example.clocks.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ClocksConfigScreen extends Screen {

    private final Screen parent;

    private ConfigSlider scaleSlider;
    private ConfigSlider xSlider;
    private ConfigSlider ySlider;

    public ClocksConfigScreen(Screen parent) {
        super(Text.literal("Clocks config"));
        this.parent = parent;
    }

    @Override
    protected void init() {

        ClocksConfig cfg = ClocksConfig.INSTANCE;

        int cx = this.width / 2;
        int y = 30;
        int gap = 23;
        int btnW = 140;

        // Main settings.

        addDrawableChild(ButtonWidget.builder(
                label("Mod Enabled", cfg.enabled),
                b -> {
                    cfg.enabled = !cfg.enabled;
                    b.setMessage(label("Mod Enabled", cfg.enabled));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("Show IRL", cfg.showIrl),
                b -> {
                    cfg.showIrl = !cfg.showIrl;
                    b.setMessage(label("Show IRL", cfg.showIrl));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("Show MC", cfg.showMc),
                b -> {
                    cfg.showMc = !cfg.showMc;
                    b.setMessage(label("Show MC", cfg.showMc));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("Villager Status", cfg.showVillagerStatus),
                b -> {
                    cfg.showVillagerStatus = !cfg.showVillagerStatus;
                    b.setMessage(label("Villager Status", cfg.showVillagerStatus));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("24h Format", cfg.format24h),
                b -> {
                    cfg.format24h = !cfg.format24h;
                    b.setMessage(label("24h Format", cfg.format24h));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("Separate Lines", cfg.separateLines),
                b -> {
                    cfg.separateLines = !cfg.separateLines;
                    b.setMessage(label("Separate Lines", cfg.separateLines));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        y += gap;

        addDrawableChild(ButtonWidget.builder(
                label("Transparent BG", cfg.transparentBackground),
                b -> {
                    cfg.transparentBackground = !cfg.transparentBackground;
                    b.setMessage(label("Transparent BG", cfg.transparentBackground));
                    ClocksConfig.save();
                }
        ).dimensions(cx - 160, y, btnW, 20).build());

        // Sliders.

        y = 30;

        scaleSlider = new ConfigSlider(
                cx + 20, y, btnW, 20,
                "Scale",
                0.25, 4.0,
                cfg.scale,
                2,
                0.05,
                v -> cfg.scale = v
        );

        addDrawableChild(scaleSlider);

        y += gap;

        xSlider = new ConfigSlider(
                cx + 20, y, btnW, 20,
                "X",
                0, Math.max(1, this.width - 100),
                cfg.x,
                0,
                1.0,
                v -> cfg.x = (int) v
        );

        addDrawableChild(xSlider);

        y += gap;

        ySlider = new ConfigSlider(
                cx + 20, y, btnW, 20,
                "Y",
                0, Math.max(1, this.height - 40),
                cfg.y,
                0,
                1.0,
                v -> cfg.y = (int) v
        );

        addDrawableChild(ySlider);

        // Reset button.

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Reset To Default"),
                b -> {
                    ClocksConfig.reset();

                    if (this.client != null) {
                        this.client.setScreen(
                                new ClocksConfigScreen(this.parent)
                        );
                    }
                }
        ).dimensions(
                cx - 160,
                this.height - 30,
                btnW,
                20
        ).build());

        // Done button.

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                b -> this.close()
        ).dimensions(
                cx + 20,
                this.height - 30,
                btnW,
                20
        ).build());
    }

    // Mouse wheel controls.

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {

        if (scaleSlider != null && scaleSlider.isMouseOver(mouseX, mouseY)) {
            scaleSlider.adjustByScroll(verticalAmount);
            return true;
        }

        if (xSlider != null && xSlider.isMouseOver(mouseX, mouseY)) {
            xSlider.adjustByScroll(verticalAmount);
            return true;
        }

        if (ySlider != null && ySlider.isMouseOver(mouseX, mouseY)) {
            ySlider.adjustByScroll(verticalAmount);
            return true;
        }

        return super.mouseScrolled(
                mouseX,
                mouseY,
                horizontalAmount,
                verticalAmount
        );
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {

        context.drawText(
                this.textRenderer,
                this.title,
                this.width / 2 - this.textRenderer.getWidth(this.title) / 2,
                12,
                0xFFFFFF,
                true
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    private static Text label(String name, boolean on) {
        return Text.literal(name + ": ")
                .append(
                        Text.literal(on ? "ON" : "OFF")
                                .styled(s -> s.withColor(
                                        on ? 0x55FF55 : 0xFF5555
                                ))
                );
    }

    static class ConfigSlider extends SliderWidget {

        private final String name;
        private final double min;
        private final double max;
        private final int decimals;
        private final double scrollStep;

        private final java.util.function.DoubleConsumer setter;

        ConfigSlider(
                int x,
                int y,
                int w,
                int h,
                String name,
                double min,
                double max,
                double current,
                int decimals,
                double scrollStep,
                java.util.function.DoubleConsumer setter
        ) {

            super(
                    x, y, w, h,
                    Text.literal(name),
                    Math.max(0.0, Math.min(
                            1.0,
                            (current - min) / (max - min)
                    ))
            );

            this.name = name;
            this.min = min;
            this.max = max;
            this.decimals = decimals;
            this.scrollStep = scrollStep;
            this.setter = setter;

            updateMessage();
        }

        @Override
        protected void updateMessage() {

            double v = min + this.value * (max - min);

            String displayedValue;

            if (decimals == 0) {
                displayedValue = String.valueOf((int) Math.round(v));
            } else {
                displayedValue = String.format(
                        "%." + decimals + "f",
                        v
                );
            }

            setMessage(Text.literal(name + ": " + displayedValue));
        }

        @Override
        protected void applyValue() {

            double v = min + this.value * (max - min);

            setter.accept(v);
            ClocksConfig.save();
        }

        public void adjustByScroll(double amount) {

            if (amount == 0) {
                return;
            }

            double current = min + this.value * (max - min);

            double newValue = current
                    + (amount > 0 ? scrollStep : -scrollStep);

            newValue = Math.max(min, Math.min(max, newValue));

            this.value = (newValue - min) / (max - min);

            updateMessage();
            applyValue();
        }
    }
}
