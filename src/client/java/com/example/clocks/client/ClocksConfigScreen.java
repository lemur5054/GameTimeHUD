
package com.example.clocks.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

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
    private boolean resetConfirmation;

    private ConfigSlider scaleSlider;
    private ConfigSlider xSlider;
    private ConfigSlider ySlider;

    public ClocksConfigScreen(Screen parent) {
        this(parent, Page.MAIN, false);
    }

    private ClocksConfigScreen(Screen parent, Page page, boolean resetConfirmation) {
        super(Component.literal("GameTimeHUD Settings"));

        this.parent = parent;
        this.page = page;
        this.resetConfirmation = resetConfirmation;
    }

    @Override
    protected void init() {
        clearWidgets();

        scaleSlider = null;
        xSlider = null;
        ySlider = null;

        int centerX = width / 2;
        int leftX = centerX - BUTTON_WIDTH - GAP / 2;
        int rightX = centerX + GAP / 2;

        switch (page) {
            case MAIN -> initMainPage(centerX);
            case GENERAL -> initGeneralPage(leftX, rightX);
            case DISPLAY -> initDisplayPage(leftX, rightX);
            case POSITION -> initPositionPage(leftX, rightX);
        }

        initFooter(centerX);
    }

    private void initMainPage(int centerX) {
        int startY = height / 2 - 65;

        addButton("General", centerX - BUTTON_WIDTH / 2, startY,
                () -> openPage(Page.GENERAL));

        addButton("Display", centerX - BUTTON_WIDTH / 2, startY + 30,
                () -> openPage(Page.DISPLAY));

        addButton("Position & Size", centerX - BUTTON_WIDTH / 2, startY + 60,
                () -> openPage(Page.POSITION));
    }

    private void initGeneralPage(int leftX, int rightX) {
        int startY = height / 2 - 45;

        addToggle(
                "HUD Enabled",
                leftX,
                startY,
                () -> ClocksConfig.INSTANCE.enabled,
                value -> ClocksConfig.INSTANCE.enabled = value
        );

        addToggle(
                "IRL Time",
                rightX,
                startY,
                () -> ClocksConfig.INSTANCE.showIrl,
                value -> ClocksConfig.INSTANCE.showIrl = value
        );

        addToggle(
                "Minecraft Time",
                leftX,
                startY + 30,
                () -> ClocksConfig.INSTANCE.showMc,
                value -> ClocksConfig.INSTANCE.showMc = value
        );

        addToggle(
                "Villager Status",
                rightX,
                startY + 30,
                () -> ClocksConfig.INSTANCE.showVillagerStatus,
                value -> ClocksConfig.INSTANCE.showVillagerStatus = value
        );
    }

    private void initDisplayPage(int leftX, int rightX) {
        int startY = height / 2 - 30;

        addToggle(
                "24-Hour Format",
                leftX,
                startY,
                () -> ClocksConfig.INSTANCE.format24h,
                value -> ClocksConfig.INSTANCE.format24h = value
        );

        addToggle(
                "Single Line",
                rightX,
                startY,
                () -> !ClocksConfig.INSTANCE.separateLines,
                value -> ClocksConfig.INSTANCE.separateLines = !value
        );

        addToggle(
                "Show Background",
                leftX,
                startY + 30,
                () -> !ClocksConfig.INSTANCE.transparentBackground,
                value -> ClocksConfig.INSTANCE.transparentBackground = !value
        );
    }

    private void initPositionPage(int leftX, int rightX) {
        int topY = height / 2 - 65;
        int bottomY = height / 2 + 15;

        addAlignmentButton(leftX, topY);

        ySlider = addSlider(
                "Vertical Offset",
                rightX,
                topY,
                -500,
                500,
                ClocksConfig.INSTANCE.y,
                1,
                value -> ClocksConfig.INSTANCE.y = (int) Math.round(value),
                "%.0f"
        );

        scaleSlider = addSlider(
                "HUD Scale",
                leftX,
                bottomY,
                0.5,
                4.0,
                ClocksConfig.INSTANCE.scale,
                1,
                value -> ClocksConfig.INSTANCE.scale = value,
                "%.2fx"
        );

        xSlider = addSlider(
                "Horizontal Offset",
                rightX,
                bottomY,
                -500,
                500,
                ClocksConfig.INSTANCE.x,
                1,
                value -> ClocksConfig.INSTANCE.x = (int) Math.round(value),
                "%.0f"
        );
    }

    private void initFooter(int centerX) {
        int footerY = height - 30;

        if (page == Page.MAIN) {
            if (resetConfirmation) {
                addButton(
                        "Confirm Reset",
                        centerX - BUTTON_WIDTH - GAP / 2,
                        footerY,
                        () -> {
                            ClocksConfig.reset();
                            resetConfirmation = false;
                            refresh();
                        }
                );

                addButton(
                        "Cancel",
                        centerX + GAP / 2,
                        footerY,
                        () -> {
                            resetConfirmation = false;
                            refresh();
                        }
                );
            } else {
                addButton(
                        "Reset Defaults",
                        centerX - BUTTON_WIDTH - GAP / 2,
                        footerY,
                        () -> {
                            resetConfirmation = true;
                            refresh();
                        }
                );

                addButton(
                        "Done",
                        centerX + GAP / 2,
                        footerY,
                        this::onClose
                );
            }
        } else {
            addButton(
                    "< Back",
                    centerX - BUTTON_WIDTH - GAP / 2,
                    footerY,
                    () -> openPage(Page.MAIN)
            );

            addButton(
                    "Done",
                    centerX + GAP / 2,
                    footerY,
                    this::onClose
            );
        }
    }

    private void addButton(String label, int x, int y, Runnable action) {
        addRenderableWidget(
                Button.builder(
                                Component.literal(label),
                                button -> action.run()
                        )
                        .bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT)
                        .build()
        );
    }

    private void addToggle(
            String label,
            int x,
            int y,
            Supplier<Boolean> getter,
            Consumer<Boolean> setter
    ) {
        addButton(
                toggleLabel(label, getter.get()),
                x,
                y,
                () -> {
                    setter.accept(!getter.get());
                    ClocksConfig.save();
                    refresh();
                }
        );
    }

    private String toggleLabel(String label, boolean enabled) {
        return label + ": " + (enabled ? "ON" : "OFF");
    }

    private void addAlignmentButton(int x, int y) {
        addButton(
                "Alignment: " + alignmentLabel(),
                x,
                y,
                () -> {
                    cycleAlignment();
                    ClocksConfig.save();
                    refresh();
                }
        );
    }

    private String alignmentLabel() {
        return switch (ClocksConfig.INSTANCE.alignment) {
            case "TOP_RIGHT" -> "Top Right";
            case "BOTTOM_LEFT" -> "Bottom Left";
            case "BOTTOM_RIGHT" -> "Bottom Right";
            case "CENTER" -> "Center";
            default -> "Top Left";
        };
    }

    private void cycleAlignment() {
        ClocksConfig.INSTANCE.alignment = switch (ClocksConfig.INSTANCE.alignment) {
            case "TOP_LEFT" -> "TOP_RIGHT";
            case "TOP_RIGHT" -> "BOTTOM_LEFT";
            case "BOTTOM_LEFT" -> "BOTTOM_RIGHT";
            case "BOTTOM_RIGHT" -> "CENTER";
            default -> "TOP_LEFT";
        };
    }

    private ConfigSlider addSlider(
            String name,
            int x,
            int y,
            double minimum,
            double maximum,
            double initialValue,
            double scrollStep,
            DoubleConsumer setter,
            String format
    ) {
        ConfigSlider slider = new ConfigSlider(
                x,
                y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                name,
                minimum,
                maximum,
                initialValue,
                scrollStep,
                setter,
                format
        );

        addRenderableWidget(slider);
        return slider;
    }

    private void openPage(Page target) {
        page = target;
        resetConfirmation = false;
        refresh();
    }

    private void refresh() {
        minecraft.gui.setScreen(
                new ClocksConfigScreen(parent, page, resetConfirmation)
        );
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape()) {
            if (page != Page.MAIN) {
                openPage(Page.MAIN);
            } else {
                onClose();
            }

            return true;
        }

        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(
            double mouseX,
            double mouseY,
            double scrollX,
            double scrollY
    ) {
        if (scrollY != 0) {
            if (adjustSlider(scaleSlider, mouseX, mouseY, scrollY)) {
                return true;
            }

            if (adjustSlider(xSlider, mouseX, mouseY, scrollY)) {
                return true;
            }

            if (adjustSlider(ySlider, mouseX, mouseY, scrollY)) {
                return true;
            }
        }

        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private boolean adjustSlider(
            ConfigSlider slider,
            double mouseX,
            double mouseY,
            double scrollAmount
    ) {
        if (slider == null || !slider.isMouseOver(mouseX, mouseY)) {
            return false;
        }

        slider.adjustByScroll(scrollAmount);
        return true;
    }

    @Override
    public void onClose() {
        ClocksConfig.save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float delta
    ) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        int centerX = width / 2;

        String heading = switch (page) {
            case MAIN -> "GameTimeHUD Settings";
            case GENERAL -> "GENERAL";
            case DISPLAY -> "DISPLAY";
            case POSITION -> "POSITION & SIZE";
        };

        graphics.centeredText(
                font,
                Component.literal(heading),
                centerX,
                20,
                0xFFFFFFFF
        );

        if (page == Page.MAIN && resetConfirmation) {
            graphics.centeredText(
                    font,
                    Component.literal("Are you sure you want to reset all settings?"),
                    centerX,
                    height - 55,
                    0xFFFF5555
            );
        } else if (page != Page.MAIN) {
            graphics.centeredText(
                    font,
                    Component.literal("Changes are saved automatically"),
                    centerX,
                    height - 55,
                    0xFFAAAAAA
            );
        }
    }

    private static class ConfigSlider extends AbstractSliderButton {

        private final String name;
        private final double minimum;
        private final double maximum;
        private final double scrollStep;
        private final DoubleConsumer setter;
        private final String format;

        private ConfigSlider(
                int x,
                int y,
                int width,
                int height,
                String name,
                double minimum,
                double maximum,
                double initialValue,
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
                    normalise(initialValue, minimum, maximum)
            );

            this.name = name;
            this.minimum = minimum;
            this.maximum = maximum;
            this.scrollStep = scrollStep;
            this.setter = setter;
            this.format = format;

            updateMessage();
        }

        private static double normalise(
                double value,
                double minimum,
                double maximum
        ) {
            if (!Double.isFinite(value)) {
                value = minimum;
            }

            return Math.max(
                    0.0,
                    Math.min(1.0, (value - minimum) / (maximum - minimum))
            );
        }

        private double actualValue() {
            return minimum + value * (maximum - minimum);
        }

        @Override
        protected void updateMessage() {
            setMessage(
                    Component.literal(
                            name + ": " +
                                    String.format(Locale.ROOT, format, actualValue())
                    )
            );
        }

        @Override
        protected void applyValue() {
            setter.accept(actualValue());
            ClocksConfig.save();
        }

        private void adjustByScroll(double amount) {
            if (amount == 0) {
                return;
            }

            double change = Math.signum(amount)
                    * scrollStep
                    / (maximum - minimum);

            setValue(value + change);
        }
    }
}
