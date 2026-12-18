package com.example.clocks.client;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
public class ClocksConfig {
    public boolean showIrl = true;
    public boolean showMc = true;
    public boolean format24h = true;
    public boolean separateLines = true;
    public double scale = 1.0;
    public int x = 7;
    public int y = 16;
    public static ClocksConfig INSTANCE = new ClocksConfig();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("clocks.json"); }
    public static void load() { try { if (Files.exists(path())) INSTANCE = GSON.fromJson(Files.readString(path()), ClocksConfig.class); } catch (Exception ignored) {} }
    public static void save() { try { Files.writeString(path(), GSON.toJson(INSTANCE)); } catch (IOException e) { e.printStackTrace(); } }
    public static void reset() { INSTANCE = new ClocksConfig(); save(); }
}
