package pl.xmas.helper;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Config {
    public boolean hearts = true;
    public boolean pearl = true;
    public boolean locks = true;
    /** 0-8 pasek, 9-35 plecak, 36-39 zbroja, 40 lewa ręka */
    public Set<Integer> lockedSlots = new HashSet<>();
    public int totemSlot = 40; // -1 = brak

    public static Config INSTANCE = new Config();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("xmashelper.json");
    }

    public static void load() {
        try {
            if (Files.exists(file())) {
                Config c = new Gson().fromJson(Files.readString(file()), Config.class);
                if (c != null) INSTANCE = c;
            }
        } catch (Exception e) {
            System.err.println("[xmashelper] Błąd konfiguracji: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(file(), new Gson().toJson(INSTANCE));
        } catch (IOException e) {
            System.err.println("[xmashelper] Nie można zapisać: " + e.getMessage());
        }
    }
}
