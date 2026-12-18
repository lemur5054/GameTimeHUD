
package com.example.clocks.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ClocksConfig {

    // Main settings
    public boolean enabled = true;
    public boolean showIrl = true;
    public boolean showMc = true;
    public boolean showVillagerStatus = false;

    // Display settings
    public boolean format24h = true;
    public boolean separateLines = true;
    public boolean transparentBackground = false;

    // HUD positioning and size
    public double scale = 1.0;
    public int x = 7;
    public int y = 16;

    // HUD alignment
    public String alignment = "TOP_LEFT";

    // Active configuration
    public static ClocksConfig INSTANCE = new ClocksConfig();

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static Path path() {
        return FabricLoader.getInstance()
                .getConfigDir()
                .resolve("clocks.json");
    }

    public static void load() {

        try {
            if (Files.exists(path())) {

                ClocksConfig loaded = GSON.fromJson(
                        Files.readString(path()),
                        ClocksConfig.class
                );

                if (loaded != null) {
                    INSTANCE = loaded;
                }
            }

            if (INSTANCE.alignment == null
                    || !isValidAlignment(INSTANCE.alignment)) {
                INSTANCE.alignment = "TOP_LEFT";
            }

        } catch (Exception e) {

            System.err.println("[GameTimeHUD] Failed to load config:");
            e.printStackTrace();

            INSTANCE = new ClocksConfig();
        }
    }

    public static void save() {

        try {
            Files.createDirectories(path().getParent());

            Files.writeString(
                    path(),
                    GSON.toJson(INSTANCE)
            );

        } catch (IOException e) {

            System.err.println("[GameTimeHUD] Failed to save config:");
            e.printStackTrace();
        }
    }

    public static void reset() {
        INSTANCE = new ClocksConfig();
        save();
    }

    private static boolean isValidAlignment(String alignment) {
        return alignment.equals("TOP_LEFT")
                || alignment.equals("TOP_RIGHT")
                || alignment.equals("BOTTOM_LEFT")
                || alignment.equals("BOTTOM_RIGHT")
                || alignment.equals("CENTER");
    }
}
