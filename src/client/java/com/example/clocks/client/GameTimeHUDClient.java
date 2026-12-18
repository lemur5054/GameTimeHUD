
package com.example.clocks.client;

import com.example.clocks.GameTimeHUD;
import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class GameTimeHUDClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(
					GameTimeHUD.id("main")
			);

	private static KeyMapping toggleModKey;
	private static KeyMapping openSettingsKey;

	@Override
	public void onInitializeClient() {

		ClocksConfig.load();

		// Toggle HUD keybind.
		toggleModKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.clocks.toggle_mod",
						InputConstants.Type.KEYSYM,
						InputConstants.UNKNOWN.getValue(),
						CATEGORY
				)
		);

		// Open settings keybind.
		openSettingsKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping(
						"key.clocks.open_settings",
						InputConstants.Type.KEYSYM,
						InputConstants.UNKNOWN.getValue(),
						CATEGORY
				)
		);

		// Handle keybinds.
		ClientTickEvents.END_CLIENT_TICK.register(client -> {

			while (toggleModKey.consumeClick()) {

				ClocksConfig.INSTANCE.enabled =
						!ClocksConfig.INSTANCE.enabled;

				ClocksConfig.save();

				GameTimeHUD.LOGGER.info(
						"GameTimeHUD "
								+ (ClocksConfig.INSTANCE.enabled
								? "enabled"
								: "disabled")
				);
			}

			while (openSettingsKey.consumeClick()) {

				if (client.screen == null) {
					client.setScreen(
							new ClocksConfigScreen(null)
					);
				}
			}
		});

		// Register HUD.
		HudElementRegistry.addLast(
				GameTimeHUD.id("clock_hud"),
				ClocksHud::render
		);

		GameTimeHUD.LOGGER.info("GameTimeHUD client initialized!");
	}
}
