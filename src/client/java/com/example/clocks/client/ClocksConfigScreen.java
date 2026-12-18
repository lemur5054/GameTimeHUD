
package com.example.clocks.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;

public class ClocksConfigScreen extends Screen {

    private final Screen parent;

    private static final int BUTTON_WIDTH = 180;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 6;

    private static final String[] ALIGNMENTS = {
            "TOP_LEFT",
            "TOP_RIGHT",
            "BOTTOM_LEFT",
            "BOTTOM_RIGHT",
            "CENTER"
    };

    private boolean resetConfirmation = false;

    public ClocksConfigScreen(Screen parent) {
        super(Component.literal("GameTimeHUD Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {

        ClocksConfig cfg = ClocksConfig.INSTANCE;

        int centerX = this.width / 2;
        int leftX = centerX - BUTTON_WIDTH - GAP / 2;
        int rightX = centerX + GAP / 2;

        int startY = 55;
        int row = 26;

        // GENERAL SETTINGS

        addToggle(leftX, startY, "HUD Enabled",
                cfg.enabled, value -> cfg.enabled = value);

        addToggle(rightX, startY, "IRL Time",
                cfg.showIrl, value -> cfg.showIrl = value);

        addToggle(leftX, startY + row, "Minecraft Time",
                cfg.showMc, value -> cfg.showMc = value);

        addToggle(rightX, startY + row, "Villager Status",
                cfg.showVillagerStatus,
                value -> cfg.showVillagerStatus = value);

        // DISPLAY SETTINGS

        addToggle(leftX, startY + row * 3, "24-Hour Format",
                cfg.format24h, value -> cfg.format24h = value);

        // Inverted option: ON means one combined line.
        addToggle(rightX, startY + row * 3, "Single Line",
                !cfg.separateLines,
                value -> cfg.separateLines = !value);

        // Inverted option: ON means background is visible.
        addToggle(leftX, startY + row * 4, "Show Background",
                !cfg.transparentBackground,
                value -> cfg.transparentBackground = !value);

        // POSITION AND SIZE

        addButton(
                leftX,
                startY + row * 6,
                "Alignment: " + getAlignmentName(cfg.alignment),
                this::cycleAlignment
        );

        addSlider(
                leftX,
                startY + row * 7,
                "HUD Scale",
                0.5,
                3.0,
                cfg.scale,
                0.1,
                value -> cfg.scale = value,
                "%.1f"
        );

        addSlider(
                rightX,
                startY + row * 7,
                "Horizontal Offset",
                0,
                400,
                cfg.x,
                1,
                value -> cfg.x = (int) Math.round(value),
                "%.0f"
        );

        addSlider(
                leftX,
                startY + row * 8,
                "Vertical Offset",
                0,
                250,
                cfg.y,
                1,
                value -> cfg.y = (int) Math.round(value),
                "%.0f"
        );

        // RESET AND DONE

        String resetText = resetConfirmation
                ? "Confirm Reset?"
                : "Reset Defaults";

        addButton(
                leftX,
                this.height - 35,
                resetText,
                () -> {

                    if (!resetConfirmation) {
                        resetConfirmation = true;
                    } else {
                        ClocksConfig.reset();
                        resetConfirmation = false;
                    }

                    rebuildWidgets();
                }
        );

        addButton(
                rightX,
                this.height - 35,
                resetConfirmation ? "Cancel" : "Done",
                () -> {

                    if (resetConfirmation) {
                        resetConfirmation = false;
                        rebuildWidgets();
                    } else {
                        onClose();
                    }
                }
        );
    }

    private void cycleAlignment() {

        ClocksConfig cfg = ClocksConfig.INSTANCE;

        int currentIndex = 0;

        for (int i = 0; i < ALIGNMENTS.length; i++) {
            if (ALIGNMENTS[i].equals(cfg.alignment)) {
                currentIndex = i;
                break;
            }
        }

        cfg.alignment = ALIGNMENTS[
                (currentIndex + 1) % ALIGNMENTS.length
                ];

        saveAndRefresh();
    }

    private String getAlignmentName(String alignment) {

        if (alignment == null) {
            return "Top Left";
        }

        return switch (alignment) {
            case "TOP_RIGHT" -> "Top Right";
            case "BOTTOM_LEFT" -> "Bottom Left";
            case "BOTTOM_RIGHT" -> "Bottom Right";
            case "CENTER" -> "Centre";
            default -> "Top Left";
        };
    }

    private void addToggle(
            int x,
            int y,
            String name,
            boolean currentValue,
            java.util.function.Consumer<Boolean> setter
    ) {

        addButton(
                x,
                y,
                name + ": " + (currentValue ? "ON" : "OFF"),
                () -> {
                    setter.accept(!currentValue);
                    saveAndRefresh();
                }
        );
    }

    private void addButton(
            int x,
            int y,
            String label,
            Runnable action
    ) {

        this.addRenderableWidget(
                Button.builder(
                        Component.literal(label),
                        button -> action.run()
                ).bounds(
                        x,
                        y,
                        BUTTON_WIDTH,
                        BUTTON_HEIGHT
                ).build()
        );
    }

    private void addSlider(
            int x,
            int y,
            String name,
            double minimum,
            double maximum,
            double initialValue,
            double scrollStep,
            DoubleConsumer setter,
            String format
    ) {

        double clamped = Math.max(
                minimum,
                Math.min(maximum, initialValue)
        );

        double normalized = (clamped - minimum)
                / (maximum - minimum);

        this.addRenderableWidget(
                new ConfigSlider(
                        x,
                        y,
                        BUTTON_WIDTH,
                        BUTTON_HEIGHT,
                        name,
                        normalized,
                        minimum,
                        maximum,
                        scrollStep,
                        setter,
                        format
                )
        );
    }

    private void saveAndRefresh() {
        ClocksConfig.save();
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        ClocksConfig.save();
        this.minecraft.setScreen(parent);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {

        super.extractRenderState(
                graphics,
                mouseX,
                mouseY,
                delta
        );

        int centerX = this.width / 2;
        int leftX = centerX - BUTTON_WIDTH - GAP / 2;

        graphics.centeredText(
                this.font,
                this.title,
                centerX,
                20,
                0xFFFFFFFF
        );

        graphics.text(
                this.font,
                "GENERAL",
                leftX,
                39,
                0xFF55FFFF,
                true
        );

        graphics.text(
                this.font,
                "DISPLAY",
                leftX,
                115,
                0xFF55FFFF,
                true
        );

        graphics.text(
                this.font,
                "POSITION & SIZE",
                leftX,
                190,
                0xFF55FFFF,
                true
        );

        graphics.centeredText(
                this.font,
                Component.literal("Changes are saved automatically"),
                centerX,
                this.height - 48,
                0xFFAAAAAA
        );
    }

    private static class ConfigSlider extends AbstractSliderButton {

        private final String name;
        private final double minimum;
        private final double maximum;
        private final double scrollStep;
        private final DoubleConsumer setter;
        private final String format;

        protected ConfigSlider(
                int x,
                int y,
                int width,
                int height,
                String name,
                double initialValue,
                double minimum,
                double maximum,
                double scrollStep,
                DoubleConsumer setter,
                String format
        ) {

            super(
                    x,
                    y,
                    width,
                    height,
                    Component.empty(),
                    initialValue
            );

            this.name = name;
            this.minimum = minimum;
            this.maximum = maximum;
            this.scrollStep = scrollStep;
            this.setter = setter;
            this.format = format;

            updateMessage();
        }

        @Override
        protected void updateMessage() {

            double actualValue = minimum
                    + value * (maximum - minimum);

            setMessage(
                    Component.literal(
                            name + ": "
                                    + String.format(format, actualValue)
                    )
            );
        }

        @Override
        protected void applyValue() {

            double actualValue = minimum
                    + value * (maximum - minimum);

            setter.accept(actualValue);

            ClocksConfig.save();

            updateMessage();
        }

        @Override
        public boolean mouseScrolled(
                double mouseX,
                double mouseY,
                double scrollX,
                double scrollY
        ) {

            if (!this.isMouseOver(mouseX, mouseY)) {
                return false;
            }

            if (scrollY == 0) {
                return true;
            }

            double adjustment = scrollStep
                    / (maximum - minimum);

            value = Math.max(
                    0.0,
                    Math.min(
                            1.0,
                            value + Math.signum(scrollY) * adjustment
                    )
            );

            applyValue();

            return true;
        }
    }
}
