
package com.example.clocks.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;

public class GameTimeHUDClient implements ClientModInitializer {

    private static final KeyBinding.Category CATEGORY =
            KeyBinding.Category.create(
                    Identifier.of("clocks", "general")
            );

    private static KeyBinding toggleModKey;
    private static KeyBinding openSettingsKey;

    @Override
    public void onInitializeClient() {

        ClocksConfig.load();

        toggleModKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.clocks.toggle_mod",
                        InputUtil.Type.KEYSYM,
                        InputUtil.UNKNOWN_KEY.getCode(),
                        CATEGORY
                )
        );

        openSettingsKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.clocks.open_settings",
                        InputUtil.Type.KEYSYM,
                        InputUtil.UNKNOWN_KEY.getCode(),
                        CATEGORY
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            while (toggleModKey.wasPressed()) {
                ClocksConfig.INSTANCE.enabled =
                        !ClocksConfig.INSTANCE.enabled;

                ClocksConfig.save();
            }

            while (openSettingsKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(
                            new ClocksConfigScreen(null)
                    );
                }
            }
        });

        HudElementRegistry.addLast(
                Identifier.of("clocks", "clock_hud"),
                ClocksHud::render
        );
    }
}
