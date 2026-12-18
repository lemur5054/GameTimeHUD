
package com.example.clocks.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

public class ClocksConfigScreen extends Screen {

    private enum Page {
        MAIN,
        GENERAL,
        DISPLAY,
        POSITION
    }

    private static final int BUTTON_WIDTH = 180;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 8;

    private final Screen parent;

    private Page page;
    private boolean resetConfirmation = false;

    private ConfigSlider scaleSlider;
    private ConfigSlider xSlider;
    private ConfigSlider ySlider;

    public ClocksConfigScreen(Screen parent) {
        this(parent, Page.MAIN, false);
    }

    private ClocksConfigScreen(
            Screen parent,
            Page page,
            boolean resetConfirmation
    ) {
        super(Text.literal("GameTimeHUD Settings"));

        this.parent = parent;
        this.page = page;
        this.resetConfirmation = resetConfirmation;
    }

    @Override
    protected void init() {
        clearChildren();

        scaleSlider = null;
        xSlider = null;
        ySlider = null;

        int centerX = width / 2;
        int leftX = centerX - BUTTON_WIDTH - GAP / 2;
        int rightX = centerX + GAP / 2;

        int contentWidth = BUTTON_WIDTH * 2 + GAP;

        switch (page) {
            case MAIN -> initMain(centerX);
            case GENERAL -> initGeneral(leftX, rightX);
            case DISPLAY -> initDisplay(leftX, rightX);
            case POSITION -> initPosition(leftX, rightX, contentWidth);
        }

        initFooter(leftX, rightX);
    }

    private void initMain(int centerX) {
        int y = height / 2 - 65;

        addCategoryButton(
                centerX,
                y,
                "General",
                Page.GENERAL
        );

        addCategoryButton(
                centerX,
                y + 30,
                "Display",
                Page.DISPLAY
        );

        addCategoryButton(
                centerX,
                y + 60,
                "Position & Size",
                Page.POSITION
        );
    }

    private void addCategoryButton(
            int centerX,
            int y,
            String label,
            Page target
    ) {
        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal(label + "  >"),
                        button -> openPage(target)
                ).dimensions(
                        centerX - BUTTON_WIDTH / 2,
                        y,
                        BUTTON_WIDTH,
                        BUTTON_HEIGHT
                ).build()
        );
    }

    private void initGeneral(int leftX, int rightX) {
        int y = height / 2 - 45;

        addToggle(
                leftX, y,
                "HUD Enabled",
                () -> ClocksConfig.INSTANCE.enabled,
                value -> ClocksConfig.INSTANCE.enabled = value
        );

        addToggle(
                rightX, y,
                "IRL Time",
                () -> ClocksConfig.INSTANCE.showIrl,
                value -> ClocksConfig.INSTANCE.showIrl = value
        );

        addToggle(
                leftX, y + 30,
                "Minecraft Time",
                () -> ClocksConfig.INSTANCE.showMc,
                value -> ClocksConfig.INSTANCE.showMc = value
        );

        addToggle(
                rightX, y + 30,
                "Villager Status",
                () -> ClocksConfig.INSTANCE.showVillagerStatus,
                value -> ClocksConfig.INSTANCE.showVillagerStatus = value
        );
    }

    private void initDisplay(int leftX, int rightX) {
        int y = height / 2 - 30;

        addToggle(
                leftX, y,
                "24-Hour Format",
                () -> ClocksConfig.INSTANCE.format24h,
                value -> ClocksConfig.INSTANCE.format24h = value
        );

        addToggle(
                rightX, y,
                "Single Line",
                () -> !ClocksConfig.INSTANCE.separateLines,
                value -> ClocksConfig.INSTANCE.separateLines = !value
        );

        addToggle(
                leftX, y + 30,
                "Show Background",
                () -> !ClocksConfig.INSTANCE.transparentBackground,
                value -> ClocksConfig.INSTANCE.transparentBackground = !value
        );
    }

    private void initPosition(
            int leftX,
            int rightX,
            int contentWidth
    ) {
        int y = height / 2 - 65;

        addDrawableChild(
                ButtonWidget.builder(
                        Text.literal(
                                "Alignment: " + alignmentLabel()
                        ),
                        button -> {
                            cycleAlignment();
                            refresh();
                        }
                ).dimensions(
                        width / 2 - contentWidth / 2,
                        y,
                        contentWidth,
                        BUTTON_HEIGHT
                ).build()
        );

        scaleSlider = new ConfigSlider(
                leftX,
                y + 32,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                "HUD Scale",
                0.5,
                4.0,
                ClocksConfig.INSTANCE.scale,
                value -> ClocksConfig.INSTANCE.scale = value,
                "%.2fx"
        );

        xSlider = new ConfigSlider(
                rightX,
                y + 32,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                "Horizontal Offset",
                -500,
                500,
                ClocksConfig.INSTANCE.x,
                value -> ClocksConfig.INSTANCE.x = (int) Math.round(value),
                "%.0f"
        );

        ySlider = new ConfigSlider(
                leftX,
                y + 62,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                "Vertical Offset",
                -500,
                500,
                ClocksConfig.INSTANCE.y,
                value -> ClocksConfig.INSTANCE.y = (int) Math.round(value),
                "%.0f"
        );

        addDrawableChild(scaleSlider);
        addDrawableChild(xSlider);
        addDrawableChild(ySlider);
    }

    private void addToggle(
            int x,
            int y,
            String label,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter
    ) {
        addDrawableChild(
                ButtonWidget.builder(
                        toggleLabel(label, getter.get()),
                        button -> {
                            setter.accept(!getter.get());
                            ClocksConfig.save();
                            refresh();
                        }
                ).dimensions(
                        x,
                        y,
                        BUTTON_WIDTH,
                        BUTTON_HEIGHT
                ).build()
        );
    }

    private Text toggleLabel(String label, boolean enabled) {
        return Text.literal(
                label + ": " + (enabled ? "ON" : "OFF")
        );
    }

    private String alignmentLabel() {
        String alignment = ClocksConfig.INSTANCE.alignment;

        if (alignment == null) {
            return "Top Left";
        }

        return switch (alignment) {
            case "TOP_RIGHT" -> "Top Right";
            case "BOTTOM_LEFT" -> "Bottom Left";
            case "BOTTOM_RIGHT" -> "Bottom Right";
            case "CENTER" -> "Center";
            default -> "Top Left";
        };
    }

    private void cycleAlignment() {
        String current = ClocksConfig.INSTANCE.alignment;

        if (current == null) {
            current = "TOP_LEFT";
        }

        ClocksConfig.INSTANCE.alignment = switch (current) {
            case "TOP_LEFT" -> "TOP_RIGHT";
            case "TOP_RIGHT" -> "BOTTOM_LEFT";
            case "BOTTOM_LEFT" -> "BOTTOM_RIGHT";
            case "BOTTOM_RIGHT" -> "CENTER";
            default -> "TOP_LEFT";
        };

        ClocksConfig.save();
    }

    private void initFooter(int leftX, int rightX) {
        int footerY = height - 30;

        if (page == Page.MAIN) {
            if (resetConfirmation) {
                addDrawableChild(
                        ButtonWidget.builder(
                                Text.literal("Confirm Reset"),
                                button -> {
                                    ClocksConfig.reset();
                                    resetConfirmation = false;
                                    refresh();
                                }
                        ).dimensions(
                                leftX,
                                footerY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        ).build()
                );

                addDrawableChild(
                        ButtonWidget.builder(
                                Text.literal("Cancel"),
                                button -> {
                                    resetConfirmation = false;
                                    refresh();
                                }
                        ).dimensions(
                                rightX,
                                footerY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        ).build()
                );
            } else {
                addDrawableChild(
                        ButtonWidget.builder(
                                Text.literal("Reset Defaults"),
                                button -> {
                                    resetConfirmation = true;
                                    refresh();
                                }
                        ).dimensions(
                                leftX,
                                footerY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        ).build()
                );

                addDrawableChild(
                        ButtonWidget.builder(
                                Text.literal("Done"),
                                button -> close()
                        ).dimensions(
                                rightX,
                                footerY,
                                BUTTON_WIDTH,
                                BUTTON_HEIGHT
                        ).build()
                );
            }
        } else {
            addDrawableChild(
                    ButtonWidget.builder(
                            Text.literal("< Back"),
                            button -> openPage(Page.MAIN)
                    ).dimensions(
                            leftX,
                            footerY,
                            BUTTON_WIDTH,
                            BUTTON_HEIGHT
                    ).build()
            );

            addDrawableChild(
                    ButtonWidget.builder(
                            Text.literal("Done"),
                            button -> close()
                    ).dimensions(
                            rightX,
                            footerY,
                            BUTTON_WIDTH,
                            BUTTON_HEIGHT
                    ).build()
            );
        }
    }

    private void openPage(Page target) {
        page = target;
        resetConfirmation = false;
        refresh();
    }

    private void refresh() {
        if (client != null) {
            client.setScreen(
                    new ClocksConfigScreen(
                            parent,
                            page,
                            resetConfirmation
                    )
            );
        }
    }

    @Override
    public void close() {
        ClocksConfig.save();

        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double horizontalAmount,
            double verticalAmount
    ) {
        if (scaleSlider != null
                && scaleSlider.isMouseOver(mouseX, mouseY)) {
            scaleSlider.adjustByScroll(verticalAmount);
            return true;
        }

        if (xSlider != null
                && xSlider.isMouseOver(mouseX, mouseY)) {
            xSlider.adjustByScroll(verticalAmount);
            return true;
        }

        if (ySlider != null
                && ySlider.isMouseOver(mouseX, mouseY)) {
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
        super.render(context, mouseX, mouseY, delta);

        String title = switch (page) {
            case MAIN -> "GameTimeHUD Settings";
            case GENERAL -> "General Settings";
            case DISPLAY -> "Display Settings";
            case POSITION -> "Position & Size";
        };

        context.drawCenteredTextWithShadow(
                textRenderer,
                Text.literal(title),
                width / 2,
                15,
                0xFFFFFFFF
        );

        if (page == Page.MAIN && resetConfirmation) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal("Are you sure you want to reset all settings?"),
                    width / 2,
                    height - 45,
                    0xFFFF5555
            );
        }
    }

    private static class ConfigSlider extends SliderWidget {

        private final String label;
        private final double min;
        private final double max;
        private final DoubleConsumer onChange;
        private final String format;

        private ConfigSlider(
                int x,
                int y,
                int width,
                int height,
                String label,
                double min,
                double max,
                double initialValue,
                DoubleConsumer onChange,
                String format
        ) {
            super(
                    x,
                    y,
                    width,
                    height,
                    Text.empty(),
                    normalise(initialValue, min, max)
            );

            this.label = label;
            this.min = min;
            this.max = max;
            this.onChange = onChange;
            this.format = format;

            updateMessage();
            applyValue();
        }

        private static double normalise(
                double value,
                double min,
                double max
        ) {
            if (!Double.isFinite(value)) {
                value = min;
            }

            return Math.max(
                    0.0,
                    Math.min(1.0, (value - min) / (max - min))
            );
        }

        private double actualValue() {
            return min + value * (max - min);
        }

        @Override
        protected void updateMessage() {
            setMessage(
                    Text.literal(
                            label + ": " + String.format(
                                    Locale.ROOT,
                                    format,
                                    actualValue()
                            )
                    )
            );
        }

        @Override
        protected void applyValue() {
            onChange.accept(actualValue());
            ClocksConfig.save();
        }

        private void adjustByScroll(double amount) {
            if (amount == 0) {
                return;
            }

            double step = 1.0 / (max - min);
            value = Math.max(
                    0.0,
                    Math.min(
                            1.0,
                            value + Math.signum(amount) * step
                    )
            );

            updateMessage();
            applyValue();
        }
    }
}
